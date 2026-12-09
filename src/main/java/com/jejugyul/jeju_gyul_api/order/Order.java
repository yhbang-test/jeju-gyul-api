package com.jejugyul.jeju_gyul_api.order;

import com.jejugyul.jeju_gyul_api.member.Member;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)   // 주문 N : 1 회원
    @JoinColumn(name = "member_id")
    private Member member;

    @Enumerated(EnumType.STRING)          // DB에 "PENDING_PAYMENT" 글자로 저장
    private OrderStatus status;

    @Column(name = "total_price")
    private Integer totalPrice;

    @Column(name = "receiver_name")
    private String receiverName;

    @Column(name = "receiver_phone")
    private String receiverPhone;

    private String address;

    @Column(name = "detail_address")
    private String detailAddress;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    // 🔥 주문 1 : N 주문상품. cascade = 주문을 저장하면 주문상품도 같이 저장
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    private List<OrderItem> orderItems = new ArrayList<>();

    protected Order() {}

    // 🔥 주문 만들기: 주문상품 연결 + 총액 계산 + 상태를 "결제대기"로
    public static Order create(Member member, String receiverName, String receiverPhone,
                               String address, String detailAddress, List<OrderItem> items) {
        Order order = new Order();
        order.member = member;
        order.receiverName = receiverName;
        order.receiverPhone = receiverPhone;
        order.address = address;
        order.detailAddress = detailAddress;
        order.status = OrderStatus.PENDING_PAYMENT;
        order.createdAt = LocalDateTime.now();

        for (OrderItem item : items) {
            order.addOrderItem(item);
        }
        order.totalPrice = order.orderItems.stream()
                .mapToInt(OrderItem::getTotalPrice)
                .sum();
        return order;
    }

    // 연관관계 편의 메서드: 양쪽을 한 번에 연결
    private void addOrderItem(OrderItem item) {
        orderItems.add(item);
        item.setOrder(this);
    }

    public Long getId() { return id; }
    public Member getMember() { return member; }
    public OrderStatus getStatus() { return status; }
    public Integer getTotalPrice() { return totalPrice; }
    public String getReceiverName() { return receiverName; }
    public String getReceiverPhone() { return receiverPhone; }
    public String getAddress() { return address; }
    public String getDetailAddress() { return detailAddress; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public List<OrderItem> getOrderItems() { return orderItems; }
}