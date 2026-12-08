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

    public Long getId() { return id; }
    public Product getProduct() { return product; }
    public Integer getWeightKg() { return weightKg; }
    public Integer getPrice() { return price; }
    public Integer getStock() { return stock; }
}