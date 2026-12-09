package com.jejugyul.jeju_gyul_api.order.dto;

import com.jejugyul.jeju_gyul_api.order.OrderItem;

public record OrderItemResponse(String productName, Integer weightKg, Integer orderPrice,
                                Integer quantity, Integer totalPrice) {

    public static OrderItemResponse from(OrderItem item) {
        return new OrderItemResponse(item.getProductName(), item.getWeightKg(),
                item.getOrderPrice(), item.getQuantity(), item.getTotalPrice());
    }
}