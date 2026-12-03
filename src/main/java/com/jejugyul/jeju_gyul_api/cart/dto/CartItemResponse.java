package com.jejugyul.jeju_gyul_api.cart.dto;

public record CartItemResponse(Long cartItemId, Long productId, String productName,
                               Integer price, Integer quantity, Integer totalPrice) {
}