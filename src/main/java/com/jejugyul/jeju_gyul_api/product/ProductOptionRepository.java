package com.jejugyul.jeju_gyul_api.product;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface ProductOptionRepository extends JpaRepository<ProductOption, Long> {

    // 🔥 비관적 락: SELECT ... FOR UPDATE
    // 이 트랜잭션이 끝날 때까지 다른 트랜잭션은 이 줄을 못 건드리고 기다림
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from ProductOption o where o.id = :id")
    Optional<ProductOption> findByIdForUpdate(@Param("id") Long id);
}