package com.jejugyul.jeju_gyul_api.order.dto;

import com.jejugyul.jeju_gyul_api.order.Order;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(Long orderId, String status, Integer totalPrice,
                            String receiverName, String address, String detailAddress,
                            LocalDateTime createdAt, List<OrderItemResponse> items) {

    public static OrderResponse from(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getStatus().name(),
                order.getTotalPrice(),
                order.getReceiverName(),
                order.getAddress(),
                order.getDetailAddress(),
                order.getCreatedAt(),
                order.getOrderItems().stream().map(OrderItemResponse::from).toList());
    }
}