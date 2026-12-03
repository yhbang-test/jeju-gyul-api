package com.jejugyul.jeju_gyul_api.cart;

import jakarta.persistence.*;
import com.jejugyul.jeju_gyul_api.member.Member;
import com.jejugyul.jeju_gyul_api.product.Product;

@Entity
@Table(name = "cart_item")
public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)   // 장바구니 항목 N : 1 회원
    @JoinColumn(name = "member_id")
    private Member member;

    @ManyToOne(fetch = FetchType.LAZY)   // 장바구니 항목 N : 1 상품
    @JoinColumn(name = "product_id")
    private Product product;

    private Integer quantity;

    protected CartItem() {}

    public CartItem(Member member, Product product, Integer quantity) {
        this.member = member;
        this.product = product;
        this.quantity = quantity;
    }

    public void addQuantity(int amount) {
        this.quantity += amount;
    }

    public Long getId() { return id; }
    public Member getMember() { return member; }
    public Product getProduct() { return product; }
    public Integer getQuantity() { return quantity; }
}