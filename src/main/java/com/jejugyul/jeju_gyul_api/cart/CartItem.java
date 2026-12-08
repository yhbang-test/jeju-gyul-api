package com.jejugyul.jeju_gyul_api.cart;

import com.jejugyul.jeju_gyul_api.member.Member;
import com.jejugyul.jeju_gyul_api.product.ProductOption;
import jakarta.persistence.*;

@Entity
@Table(name = "cart_item")
public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)   // 장바구니 항목 N : 1 회원
    @JoinColumn(name = "member_id")
    private Member member;

    @ManyToOne(fetch = FetchType.LAZY)   // 🔥 장바구니 항목 N : 1 옵션 (한라봉 5kg)
    @JoinColumn(name = "option_id")
    private ProductOption productOption;

    private Integer quantity;

    protected CartItem() {}

    public CartItem(Member member, ProductOption productOption, Integer quantity) {
        this.member = member;
        this.productOption = productOption;
        this.quantity = quantity;
    }

    public void addQuantity(int amount) {
        this.quantity += amount;
    }

    public void changeQuantity(int quantity) {
        this.quantity = quantity;
    }

    public boolean isOwnedBy(Long memberId) {
        return this.member.getId().equals(memberId);
    }

    public Long getId() { return id; }
    public Member getMember() { return member; }
    public ProductOption getProductOption() { return productOption; }
    public Integer getQuantity() { return quantity; }
}