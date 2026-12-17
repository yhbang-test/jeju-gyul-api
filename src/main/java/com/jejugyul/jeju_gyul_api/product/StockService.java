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

    // 🔥 재고 복구: 늘릴 때도 똑같이 잠그고 계산 (동시에 주문/취소가 와도 정확하게)
    @Transactional
    public void increase(Long optionId, int quantity) {
        ProductOption option = productOptionRepository.findByIdForUpdate(optionId)
                .orElseThrow(() -> new IllegalArgumentException("없는 상품 옵션입니다."));
        option.increaseStock(quantity);
    }
}