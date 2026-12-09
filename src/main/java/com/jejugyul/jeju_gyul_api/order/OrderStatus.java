package com.jejugyul.jeju_gyul_api.order;

public enum OrderStatus {
    PENDING_PAYMENT,  // 결제대기
    PAID,             // 결제완료
    SHIPPING,         // 배송중
    DELIVERED,        // 배송완료
    CANCELED          // 취소
}