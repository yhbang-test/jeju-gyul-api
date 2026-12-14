package com.jejugyul.jeju_gyul_api.product;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StockService {

    private final ProductOptionRepository productOptionRepository;

    public StockService(ProductOptionRepository productOptionRepository) {
        this.productOptionRepository = productOptionRepository;
    }

    @Transactional
    public void decrease(Long optionId, int quantity) {
        ProductOption option = productOptionRepository.findByIdForUpdate(optionId)   // 🔒 잠그면서 조회
                .orElseThrow(() -> new IllegalArgumentException("없는 상품 옵션입니다."));
        option.decreaseStock(quantity);   // 변경 감지로 UPDATE
    }                                     // 🔓 트랜잭션 끝나면 잠금 해제
}