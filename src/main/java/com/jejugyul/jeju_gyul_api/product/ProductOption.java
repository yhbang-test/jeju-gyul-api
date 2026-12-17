package com.jejugyul.jeju_gyul_api.product;

import jakarta.persistence.*;

@Entity
@Table(name = "product_option")
public class ProductOption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)   // 옵션 N : 1 상품
    @JoinColumn(name = "product_id")
    private Product product;

    @Column(name = "weight_kg")
    private Integer weightKg;

    private Integer price;
    private Integer stock;

    protected ProductOption() {}

    // 🔥 재고 차감: 부족하면 예외
    public void decreaseStock(int quantity) {
        if (quantity < 1) {
            throw new IllegalArgumentException("수량은 1개 이상이어야 합니다.");
        }
        if (this.stock < quantity) {
            throw new IllegalArgumentException(
                    product.getName() + " " + weightKg + "kg 재고가 부족합니다. (남은 수량: " + stock + ")");
        }
        this.stock -= quantity;
    }

    // 🔥 재고 복구 (주문 취소 시)
    public void increaseStock(int quantity) {
        if (quantity < 1) {
            throw new IllegalArgumentException("수량은 1개 이상이어야 합니다.");
        }
        this.stock += quantity;
    }

    public Long getId() { return id; }
    public Product getProduct() { return product; }
    public Integer getWeightKg() { return weightKg; }
    public Integer getPrice() { return price; }
    public Integer getStock() { return stock; }
}