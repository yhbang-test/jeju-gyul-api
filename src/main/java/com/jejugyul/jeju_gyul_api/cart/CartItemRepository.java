package com.jejugyul.jeju_gyul_api.cart;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    Optional<CartItem> findByMemberIdAndProductId(Long memberId, Long productId);
    List<CartItem> findByMemberId(Long memberId);
}