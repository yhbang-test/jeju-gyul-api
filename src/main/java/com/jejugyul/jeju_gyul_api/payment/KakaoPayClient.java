package com.jejugyul.jeju_gyul_api.payment;

import com.jejugyul.jeju_gyul_api.payment.dto.KakaoReadyResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.util.HashMap;
import java.util.Map;

@Component
public class KakaoPayClient {

    private final RestClient restClient;
    private final String cid;

    public KakaoPayClient(@Value("${kakaopay.secret-key}") String secretKey,
                          @Value("${kakaopay.cid}") String cid) {
        this.restClient = RestClient.builder()
                .baseUrl("https://open-api.kakaopay.com")
                .defaultHeader(HttpHeaders.AUTHORIZATION, "SECRET_KEY " + secretKey)
                .build();
        this.cid = cid;
    }

    // 결제 준비: "이 주문을 이 금액으로 결제할 거야"
    public KakaoReadyResponse ready(String orderId, String userId, String itemName,
                                    int quantity, int totalAmount,
                                    String approvalUrl, String cancelUrl, String failUrl) {
        Map<String, Object> body = new HashMap<>();
        body.put("cid", cid);
        body.put("partner_order_id", orderId);
        body.put("partner_user_id", userId);
        body.put("item_name", itemName);
        body.put("quantity", quantity);
        body.put("total_amount", totalAmount);
        body.put("tax_free_amount", 0);
        body.put("approval_url", approvalUrl);   // 결제 성공하면 돌아올 주소
        body.put("cancel_url", cancelUrl);       // 사용자가 취소하면
        body.put("fail_url", failUrl);           // 실패하면

        try {
            return restClient.post()
                    .uri("/online/v1/payment/ready")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(KakaoReadyResponse.class);
        } catch (RestClientResponseException e) {   // 카카오페이가 "안 돼"라고 응답한 경우
            throw new IllegalStateException("카카오페이 결제 준비 실패: " + e.getResponseBodyAsString());
        } catch (RestClientException e) {           // 🔥 연결 자체가 안 된 경우
            throw new IllegalStateException("카카오페이 서버에 연결할 수 없습니다: " + e.getMessage());
        }
    }

    // 결제 승인: "사용자가 결제했으니 최종 승인해줘"
    public void approve(String tid, String orderId, String userId, String pgToken) {
        Map<String, Object> body = new HashMap<>();
        body.put("cid", cid);
        body.put("tid", tid);
        body.put("partner_order_id", orderId);
        body.put("partner_user_id", userId);
        body.put("pg_token", pgToken);

        try {
            restClient.post()
                    .uri("/online/v1/payment/approve")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException e) {   // 카카오페이가 "안 돼"라고 응답한 경우
            throw new IllegalStateException("카카오페이 결제 승인 실패: " + e.getResponseBodyAsString());
        } catch (RestClientException e) {           // 🔥 연결 자체가 안 된 경우
            throw new IllegalStateException("카카오페이 서버에 연결할 수 없습니다: " + e.getMessage());
        }
    }
}