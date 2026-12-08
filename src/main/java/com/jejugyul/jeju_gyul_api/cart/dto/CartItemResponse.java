package com.jejugyul.jeju_gyul_api.cart.dto;

public record CartItemResponse(Long cartItemId, Long productId, String productName,
                               Long optionId, Integer weightKg, Integer price,
                               Integer quantity, Integer totalPrice) {
}