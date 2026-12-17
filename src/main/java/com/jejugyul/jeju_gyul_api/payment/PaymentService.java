package com.jejugyul.jeju_gyul_api.payment;

import com.jejugyul.jeju_gyul_api.order.Order;
import com.jejugyul.jeju_gyul_api.order.OrderRepository;
import com.jejugyul.jeju_gyul_api.order.OrderStatus;
import com.jejugyul.jeju_gyul_api.order.dto.OrderResponse;
import com.jejugyul.jeju_gyul_api.payment.dto.KakaoReadyResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentService {

    private final OrderRepository orderRepository;
    private final KakaoPayClient kakaoPayClient;
    private final String redirectBaseUrl;

    public PaymentService(OrderRepository orderRepository,
                          KakaoPayClient kakaoPayClient,
                          @Value("${kakaopay.redirect-base-url}") String redirectBaseUrl) {
        this.orderRepository = orderRepository;
        this.kakaoPayClient = kakaoPayClient;
        this.redirectBaseUrl = redirectBaseUrl;
    }

    // 결제 준비 → 카카오페이 결제창 주소 돌려주기
    @Transactional
    public String readyKakaoPay(Long memberId, Long orderId) {
        Order order = findMyOrder(memberId, orderId);
        if (order.getStatus() != OrderStatus.PENDING_PAYMENT) {
            throw new IllegalArgumentException("결제할 수 없는 주문입니다.");
        }

        KakaoReadyResponse response = kakaoPayClient.ready(
                String.valueOf(order.getId()),
                String.valueOf(memberId),
                order.getItemSummary(),
                order.getTotalQuantity(),
                order.getTotalPrice(),                       // 🔥 금액은 DB 주문 금액
                redirectBaseUrl + "/payment/success/" + orderId,
                redirectBaseUrl + "/payment/cancel/" + orderId,
                redirectBaseUrl + "/payment/fail/" + orderId);

        order.readyPayment(response.tid());   // 결제번호 저장 (변경 감지)
        return response.nextRedirectPcUrl();
    }

    // 결제 승인 → 주문을 결제완료로
    @Transactional
    public OrderResponse approveKakaoPay(Long memberId, Long orderId, String pgToken) {
        // 🔒 이 주문 잠그기: 승인 중에 취소가 끼어들지 못하게
        Order order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> new IllegalArgumentException("주문을 찾을 수 없습니다."));
        if (!order.isOwnedBy(memberId)) {
            throw new IllegalArgumentException("본인의 주문만 결제할 수 있습니다.");
        }

        // 이미 결제 완료된 주문이면 그대로 돌려주기 (같은 요청이 두 번 와도 안전)
        if (order.getStatus() == OrderStatus.PAID) {
            return OrderResponse.from(order);
        }
        // 🔥 취소된 주문이면 카카오페이에 승인 요청을 보내기 "전에" 막기
        //    (먼저 승인해버리면 돈은 나갔는데 주문은 취소된 상태가 됨)
        if (order.getStatus() != OrderStatus.PENDING_PAYMENT) {
            throw new IllegalArgumentException("결제할 수 없는 주문입니다. (현재 상태: " + order.getStatus() + ")");
        }
        if (order.getPaymentTid() == null) {
            throw new IllegalArgumentException("결제 준비 정보가 없습니다.");
        }

        kakaoPayClient.approve(order.getPaymentTid(),
                String.valueOf(order.getId()), String.valueOf(memberId), pgToken);
        order.markPaid();

        return OrderResponse.from(order);
    }

    private Order findMyOrder(Long memberId, Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("주문을 찾을 수 없습니다."));
        if (!order.isOwnedBy(memberId)) {
            throw new IllegalArgumentException("본인의 주문만 결제할 수 있습니다.");
        }
        return order;
    }
}