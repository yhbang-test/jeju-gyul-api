package com.jejugyul.jeju_gyul_api.product;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    // 🔥 상품 + 옵션을 한 번에 (N+1 방지)
    @Query("select distinct p from Product p left join fetch p.options order by p.id")
    List<Product> findAllWithOptions();
}