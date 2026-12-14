package com.jejugyul.jeju_gyul_api.payment.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)   // 응답에 다른 값이 많아도 필요한 것만 받기
public record KakaoReadyResponse(
        String tid,
        @JsonProperty("next_redirect_pc_url") String nextRedirectPcUrl) {
}