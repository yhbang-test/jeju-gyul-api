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

    @Enumerated(EnumType.STRING)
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

    // 🔥 카카오페이 결제 고유번호 (결제 준비 때 받음)
    @Column(name = "payment_tid")
    private String paymentTid;

    // 🔥 결제 완료 시각
    @Column(name = "paid_at")
    private LocalDateTime paidAt;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    private List<OrderItem> orderItems = new ArrayList<>();

    protected Order() {}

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

    private void addOrderItem(OrderItem item) {
        orderItems.add(item);
        item.setOrder(this);
    }

    // 🔥 내 주문인지
    public boolean isOwnedBy(Long memberId) {
        return this.member.getId().equals(memberId);
    }

    // 🔥 주문 취소: 결제대기일 때만 가능
    public void cancel() {
        if (this.status == OrderStatus.CANCELED) {
            throw new IllegalStateException("이미 취소된 주문입니다.");
        }
        if (this.status != OrderStatus.PENDING_PAYMENT) {
            throw new IllegalStateException("결제가 끝난 주문은 아직 취소할 수 없습니다. (환불 기능 준비 중)");
        }
        this.status = OrderStatus.CANCELED;
    }

    // 🔥 결제 준비: 카카오페이 결제번호 저장
    public void readyPayment(String tid) {
        checkPendingPayment();
        this.paymentTid = tid;
    }

    // 🔥 결제 완료 처리
    public void markPaid() {
        checkPendingPayment();
        this.status = OrderStatus.PAID;
        this.paidAt = LocalDateTime.now();
    }

    // "결제대기"일 때만 결제 가능 (이미 결제했거나 취소된 주문은 막기)
    private void checkPendingPayment() {
        if (this.status != OrderStatus.PENDING_PAYMENT) {
            throw new IllegalStateException("결제할 수 없는 주문입니다. (현재 상태: " + status + ")");
        }
    }

    // 🔥 결제창에 보여줄 상품 이름: "한라봉 5kg 외 2건"
    public String getItemSummary() {
        OrderItem first = orderItems.get(0);
        String name = first.getProductName() + " " + first.getWeightKg() + "kg";
        return orderItems.size() > 1 ? name + " 외 " + (orderItems.size() - 1) + "건" : name;
    }

    public int getTotalQuantity() {
        return orderItems.stream().mapToInt(OrderItem::getQuantity).sum();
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
    public String getPaymentTid() { return paymentTid; }
    public LocalDateTime getPaidAt() { return paidAt; }
    public List<OrderItem> getOrderItems() { return orderItems; }
}