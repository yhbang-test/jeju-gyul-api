package com.jejugyul.jeju_gyul_api.payment;

import com.jejugyul.jeju_gyul_api.order.dto.OrderResponse;
import com.jejugyul.jeju_gyul_api.payment.dto.KakaoApproveRequest;
import com.jejugyul.jeju_gyul_api.payment.dto.KakaoReadyRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/payments/kakao")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/ready")
    public ResponseEntity<Map<String, Object>> ready(@AuthenticationPrincipal Long memberId,
                                                     @RequestBody KakaoReadyRequest request) {
        try {
            String redirectUrl = paymentService.readyKakaoPay(memberId, request.orderId());
            return ResponseEntity.ok(Map.of("success", true, "redirectUrl", redirectUrl));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PostMapping("/approve")
    public ResponseEntity<Map<String, Object>> approve(@AuthenticationPrincipal Long memberId,
                                                       @RequestBody KakaoApproveRequest request) {
        try {
            OrderResponse order = paymentService.approveKakaoPay(memberId, request.orderId(), request.pgToken());
            return ResponseEntity.ok(Map.of("success", true, "order", order));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }
}