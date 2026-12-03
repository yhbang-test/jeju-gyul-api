package com.jejugyul.jeju_gyul_api.cart;

import com.jejugyul.jeju_gyul_api.cart.dto.AddCartRequest;
import com.jejugyul.jeju_gyul_api.cart.dto.CartItemResponse;
import com.jejugyul.jeju_gyul_api.member.Member;
import com.jejugyul.jeju_gyul_api.member.MemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.jejugyul.jeju_gyul_api.product.Product;
import com.jejugyul.jeju_gyul_api.product.ProductRepository;

import java.util.List;

@Service
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final MemberRepository memberRepository;
    private final ProductRepository productRepository;

    public CartService(CartItemRepository cartItemRepository,
                       MemberRepository memberRepository,
                       ProductRepository productRepository) {
        this.cartItemRepository = cartItemRepository;
        this.memberRepository = memberRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public void add(Long memberId, AddCartRequest request) {
        if (request.quantity() == null || request.quantity() < 1) {
            throw new IllegalArgumentException("수량은 1개 이상이어야 합니다.");
        }

        cartItemRepository.findByMemberIdAndProductId(memberId, request.productId())
                .ifPresentOrElse(
                        // 이미 담긴 귤이면 → 수량만 증가 (save 안 불러도 됨!)
                        item -> item.addQuantity(request.quantity()),
                        // 처음 담는 귤이면 → 새로 저장
                        () -> {
                            Member member = memberRepository.getReferenceById(memberId);
                            Product product = productRepository.findById(request.productId())
                                    .orElseThrow(() -> new IllegalArgumentException("없는 상품입니다."));
                            cartItemRepository.save(new CartItem(member, product, request.quantity()));
                        }
                );
    }

    @Transactional(readOnly = true)
    public List<CartItemResponse> getCart(Long memberId) {
        return cartItemRepository.findByMemberId(memberId).stream()
                .map(item -> new CartItemResponse(
                        item.getId(),
                        item.getProduct().getId(),
                        item.getProduct().getName(),
                        item.getProduct().getPrice(),
                        item.getQuantity(),
                        item.getProduct().getPrice() * item.getQuantity()))
                .toList();
    }
}