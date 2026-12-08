package com.jejugyul.jeju_gyul_api.cart;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    Optional<CartItem> findByMemberIdAndProductOptionId(Long memberId, Long optionId);

    // 🔥 장바구니 → 옵션 → 상품까지 두 단계 fetch join (쿼리 1번)
    @Query("select c from CartItem c " +
            "join fetch c.productOption o " +
            "join fetch o.product " +
            "where c.member.id = :memberId order by c.id")
    List<CartItem> findWithOptionByMemberId(@Param("memberId") Long memberId);
}