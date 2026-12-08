package com.jejugyul.jeju_gyul_api.product.dto;

import com.jejugyul.jeju_gyul_api.product.Product;
import java.util.Comparator;
import java.util.List;

public record ProductResponse(Long id, String name, String description,
                              List<ProductOptionResponse> options) {

    public static ProductResponse from(Product product) {
        List<ProductOptionResponse> options = product.getOptions().stream()
                .sorted(Comparator.comparing(o -> o.getWeightKg()))   // 3kg → 5kg → 10kg 순서
                .map(ProductOptionResponse::from)
                .toList();

        return new ProductResponse(product.getId(), product.getName(),
                product.getDescription(), options);
    }
}