package com.jejugyul.jeju_gyul_api.order;

import com.jejugyul.jeju_gyul_api.cart.CartItem;
import com.jejugyul.jeju_gyul_api.cart.CartItemRepository;
import com.jejugyul.jeju_gyul_api.member.Member;
import com.jejugyul.jeju_gyul_api.member.MemberRepository;
import com.jejugyul.jeju_gyul_api.order.dto.CreateOrderRequest;
import com.jejugyul.jeju_gyul_api.order.dto.OrderResponse;
import com.jejugyul.jeju_gyul_api.product.StockService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartItemRepository cartItemRepository;
    private final MemberRepository memberRepository;
    private final StockService stockService;

    public OrderService(OrderRepository orderRepository,
                        CartItemRepository cartItemRepository,
                        MemberRepository memberRepository,
                        StockService stockService) {
        this.orderRepository = orderRepository;
        this.cartItemRepository = cartItemRepository;
        this.memberRepository = memberRepository;
        this.stockService = stockService;
    }

    @Transactional
    public OrderResponse createOrder(Long memberId, CreateOrderRequest request) {
        validate(request);

        // ① 고른 장바구니 항목 꺼내기 (옵션은 아직 안 불러옴 → ②에서 잠그면서 불러옴)
        List<CartItem> cartItems = cartItemRepository.findAllById(request.cartItemIds());
        if (cartItems.size() != request.cartItemIds().size()) {
            throw new IllegalArgumentException("장바구니 항목을 찾을 수 없습니다.");
        }
        for (CartItem cartItem : cartItems) {
            if (!cartItem.isOwnedBy(memberId)) {
                throw new IllegalArgumentException("본인의 장바구니만 주문할 수 있습니다.");
            }
        }

        // ② 🔥 재고 차감 (옵션 id 순서대로 잠금 → 데드락 방지)
        List<CartItem> sorted = cartItems.stream()
                .sorted(Comparator.comparing(c -> c.getProductOption().getId()))
                .toList();
        for (CartItem cartItem : sorted) {
            stockService.decrease(cartItem.getProductOption().getId(), cartItem.getQuantity());
        }

        // ③ 주문상품 만들기 (가격은 DB 옵션 기준으로 복사)
        List<OrderItem> orderItems = cartItems.stream()
                .map(c -> OrderItem.of(c.getProductOption(), c.getQuantity()))
                .toList();

        // ④ 주문 저장 (cascade로 주문상품도 같이 저장)
        Member member = memberRepository.getReferenceById(memberId);
        Order order = Order.create(member,
                request.receiverName(), request.receiverPhone(),
                request.address(), request.detailAddress(),
                orderItems);
        orderRepository.save(order);

        // ⑤ 주문한 항목은 장바구니에서 삭제
        cartItemRepository.deleteAll(cartItems);

        return OrderResponse.from(order);
    }

    // 🔥 주문 취소 + 재고 복구 (하나의 트랜잭션)
    @Transactional
    public OrderResponse cancelOrder(Long memberId, Long orderId) {
        Order order = orderRepository.findByIdForUpdate(orderId)   // 🔒 이 주문 잠그기
                .orElseThrow(() -> new IllegalArgumentException("주문을 찾을 수 없습니다."));
        if (!order.isOwnedBy(memberId)) {
            throw new IllegalArgumentException("본인의 주문만 취소할 수 있습니다.");
        }

        order.cancel();   // 결제대기가 아니면 여기서 예외 → 재고 복구도 안 함

        // 재고 복구 (주문할 때처럼 옵션 id 순서대로 → 데드락 방지)
        order.getOrderItems().stream()
                .sorted(Comparator.comparing(item -> item.getProductOption().getId()))
                .forEach(item -> stockService.increase(item.getProductOption().getId(), item.getQuantity()));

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