package com.jejugyul.jeju_gyul_api.order;

import com.jejugyul.jeju_gyul_api.order.dto.CreateOrderRequest;
import com.jejugyul.jeju_gyul_api.order.dto.OrderResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(@AuthenticationPrincipal Long memberId,
                                                      @RequestBody CreateOrderRequest request) {
        try {
            OrderResponse order = orderService.createOrder(memberId, request);
            return ResponseEntity.ok(Map.of("success", true, "order", order));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @GetMapping
    public List<OrderResponse> myOrders(@AuthenticationPrincipal Long memberId) {
        return orderService.getMyOrders(memberId);
    }
}