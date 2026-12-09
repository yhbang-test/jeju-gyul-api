package com.jejugyul.jeju_gyul_api.order;

import com.jejugyul.jeju_gyul_api.cart.CartItem;
import com.jejugyul.jeju_gyul_api.cart.CartItemRepository;
import com.jejugyul.jeju_gyul_api.member.Member;
import com.jejugyul.jeju_gyul_api.member.MemberRepository;
import com.jejugyul.jeju_gyul_api.order.dto.CreateOrderRequest;
import com.jejugyul.jeju_gyul_api.order.dto.OrderResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartItemRepository cartItemRepository;
    private final MemberRepository memberRepository;

    public OrderService(OrderRepository orderRepository,
                        CartItemRepository cartItemRepository,
                        MemberRepository memberRepository) {
        this.orderRepository = orderRepository;
        this.cartItemRepository = cartItemRepository;
        this.memberRepository = memberRepository;
    }

    @Transactional
    public OrderResponse createOrder(Long memberId, CreateOrderRequest request) {
        validate(request);

        // ① 고른 장바구니 항목 꺼내기
        List<CartItem> cartItems = cartItemRepository.findWithOptionByIdIn(request.cartItemIds());
        if (cartItems.size() != request.cartItemIds().size()) {
            throw new IllegalArgumentException("장바구니 항목을 찾을 수 없습니다.");
        }
        for (CartItem cartItem : cartItems) {
            if (!cartItem.isOwnedBy(memberId)) {
                throw new IllegalArgumentException("본인의 장바구니만 주문할 수 있습니다.");
            }
        }

        // ② 주문상품 만들기 (가격은 DB 옵션 기준으로 복사)
        List<OrderItem> orderItems = cartItems.stream()
                .map(c -> OrderItem.of(c.getProductOption(), c.getQuantity()))
                .toList();

        // ③ 주문 저장 (cascade로 주문상품도 같이 저장)
        Member member = memberRepository.getReferenceById(memberId);
        Order order = Order.create(member,
                request.receiverName(), request.receiverPhone(),
                request.address(), request.detailAddress(),
                orderItems);
        orderRepository.save(order);

        // ④ 주문한 항목은 장바구니에서 삭제
        cartItemRepository.deleteAll(cartItems);

        return OrderResponse.from(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getMyOrders(Long memberId) {
        return orderRepository.findAllWithItemsByMemberId(memberId).stream()
                .map(OrderResponse::from)
                .toList();
    }

    private void validate(CreateOrderRequest request) {
        if (request.cartItemIds() == null || request.cartItemIds().isEmpty()) {
            throw new IllegalArgumentException("주문할 상품을 선택해 주세요.");
        }
        if (isBlank(request.receiverName()) || isBlank(request.receiverPhone())
                || isBlank(request.address())) {
            throw new IllegalArgumentException("받는 분 이름, 연락처, 주소를 입력해 주세요.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}