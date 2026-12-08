package com.jejugyul.jeju_gyul_api.product.dto;

import com.jejugyul.jeju_gyul_api.product.ProductOption;

public record ProductOptionResponse(Long id, Integer weightKg, Integer price, Integer stock) {

    public static ProductOptionResponse from(ProductOption option) {
        return new ProductOptionResponse(
                option.getId(), option.getWeightKg(), option.getPrice(), option.getStock());
    }
}