package com.jejugyul.jeju_gyul_api.payment.dto;

public record KakaoApproveRequest(Long orderId, String pgToken) {
}