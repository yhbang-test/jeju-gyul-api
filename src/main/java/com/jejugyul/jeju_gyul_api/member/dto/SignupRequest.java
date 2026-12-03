package com.jejugyul.jeju_gyul_api.member.dto;

public record SignupRequest(String email, String password, String name, String phone) {
}