package com.jejugyul.jeju_gyul_api.order.dto;

import java.util.List;

public record CreateOrderRequest(List<Long> cartItemIds,
                                 String receiverName,
                                 String receiverPhone,
                                 String address,
                                 String detailAddress) {
}