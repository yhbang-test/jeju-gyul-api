package com.jejugyul.jeju_gyul_api.order;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    // 내 주문 + 주문상품을 한 번에 (N+1 방지), 최신 주문부터
    @Query("select distinct o from Order o join fetch o.orderItems " +
            "where o.member.id = :memberId order by o.id desc")
    List<Order> findAllWithItemsByMemberId(@Param("memberId") Long memberId);
}