package com.jejugyul.jeju_gyul_api.cart;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    Optional<CartItem> findByMemberIdAndProductId(Long memberId, Long productId);
    List<CartItem> findByMemberId(Long memberId);

    // 🔥 N+1 방지: 장바구니 + 상품을 JOIN으로 한 번에 조회
    @Query("select c from CartItem c join fetch c.product where c.member.id = :memberId")
    List<CartItem> findWithProductByMemberId(@Param("memberId") Long memberId);
}