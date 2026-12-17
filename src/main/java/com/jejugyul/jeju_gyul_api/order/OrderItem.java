package com.jejugyul.jeju_gyul_api.order;

import com.jejugyul.jeju_gyul_api.product.ProductOption;
import jakarta.persistence.*;

@Entity
@Table(name = "order_item")
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)   // 주문상품 N : 1 주문
    @JoinColumn(name = "order_id")
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY)   // 어떤 옵션을 샀는지 (참고용)
    @JoinColumn(name = "option_id")
    private ProductOption productOption;

    // 🔥 주문 당시 값을 복사해서 저장 (스냅샷)
    @Column(name = "product_name")
    private String productName;

    @Column(name = "weight_kg")
    private Integer weightKg;

    @Column(name = "order_price")
    private Integer orderPrice;

    private Integer quantity;

    protected OrderItem() {}

    // 옵션의 "지금" 이름, 용량, 가격을 복사해서 주문상품 만들기
    public static OrderItem of(ProductOption option, int quantity) {
        OrderItem item = new OrderItem();
        item.productOption = option;
        item.productName = option.getProduct().getName();
        item.weightKg = option.getWeightKg();
        item.orderPrice = option.getPrice();
        item.quantity = quantity;
        return item;
    }

    // Order가 자기 자신을 연결할 때만 사용
    void setOrder(Order order) {
        this.order = order;
    }

    public int getTotalPrice() {
        return orderPrice * quantity;
    }

    public Long getId() { return id; }
    public String getProductName() { return productName; }
    public Integer getWeightKg() { return weightKg; }
    public Integer getOrderPrice() { return orderPrice; }
    public Integer getQuantity() { return quantity; }
    public ProductOption getProductOption() { return productOption; }   // 🔥 재고 복구할 때 어떤 옵션인지 알아야 해서
}