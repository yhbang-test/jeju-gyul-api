package com.jejugyul.jeju_gyul_api.cart;

import com.jejugyul.jeju_gyul_api.cart.dto.AddCartRequest;
import com.jejugyul.jeju_gyul_api.cart.dto.CartItemResponse;
import com.jejugyul.jeju_gyul_api.member.Member;
import com.jejugyul.jeju_gyul_api.member.MemberRepository;
import com.jejugyul.jeju_gyul_api.product.Product;
import com.jejugyul.jeju_gyul_api.product.ProductOption;
import com.jejugyul.jeju_gyul_api.product.ProductOptionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final MemberRepository memberRepository;
    private final ProductOptionRepository productOptionRepository;

    public CartService(CartItemRepository cartItemRepository,
                       MemberRepository memberRepository,
                       ProductOptionRepository productOptionRepository) {
        this.cartItemRepository = cartItemRepository;
        this.memberRepository = memberRepository;
        this.productOptionRepository = productOptionRepository;
    }

    @Transactional
    public void add(Long memberId, AddCartRequest request) {
        if (request.quantity() == null || request.quantity() < 1) {
            throw new IllegalArgumentException("수량은 1개 이상이어야 합니다.");
        }

        cartItemRepository.findByMemberIdAndProductOptionId(memberId, request.optionId())
                .ifPresentOrElse(
                        // 같은 귤 + 같은 용량이 이미 있으면 → 수량만 증가
                        item -> item.addQuantity(request.quantity()),
                        // 처음 담는 거면 → 새로 저장
                        () -> {
                            Member member = memberRepository.getReferenceById(memberId);
                            ProductOption option = productOptionRepository.findById(request.optionId())
                                    .orElseThrow(() -> new IllegalArgumentException("없는 상품 옵션입니다."));
                            cartItemRepository.save(new CartItem(member, option, request.quantity()));
                        }
                );
    }

    @Transactional(readOnly = true)
    public List<CartItemResponse> getCart(Long memberId) {
        return cartItemRepository.findWithOptionByMemberId(memberId).stream()
                .map(item -> {
                    ProductOption option = item.getProductOption();
                    Product product = option.getProduct();
                    return new CartItemResponse(
                            item.getId(),
                            product.getId(),
                            product.getName(),
                            option.getId(),
                            option.getWeightKg(),
                            option.getPrice(),
                            item.getQuantity(),
                            option.getPrice() * item.getQuantity());
                })
                .toList();
    }

    @Transactional
    public void changeQuantity(Long memberId, Long cartItemId, Integer quantity) {
        if (quantity == null || quantity < 1) {
            throw new IllegalArgumentException("수량은 1개 이상이어야 합니다.");
        }
        CartItem item = findMyItem(memberId, cartItemId);
        item.changeQuantity(quantity);
    }

    @Transactional
    public void remove(Long memberId, Long cartItemId) {
        CartItem item = findMyItem(memberId, cartItemId);
        cartItemRepository.delete(item);
    }

    private CartItem findMyItem(Long memberId, Long cartItemId) {
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new IllegalArgumentException("장바구니 항목을 찾을 수 없습니다."));
        if (!item.isOwnedBy(memberId)) {
            throw new IllegalArgumentException("본인의 장바구니만 수정할 수 있습니다.");
        }
        return item;
    }
}