package com.jejugyul.jeju_gyul_api.order;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    // 내 주문 + 주문상품을 한 번에 (N+1 방지), 최신 주문부터
    @Query("select distinct o from Order o join fetch o.orderItems " +
            "where o.member.id = :memberId order by o.id desc")
    List<Order> findAllWithItemsByMemberId(@Param("memberId") Long memberId);

    // 🔥 주문 한 줄 잠그면서 조회 (취소와 결제 승인이 동시에 오는 걸 막기)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from Order o where o.id = :id")
    Optional<Order> findByIdForUpdate(@Param("id") Long id);
}