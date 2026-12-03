package com.jejugyul.jeju_gyul_api.cart;

import com.jejugyul.jeju_gyul_api.cart.dto.AddCartRequest;
import com.jejugyul.jeju_gyul_api.cart.dto.CartItemResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> add(@AuthenticationPrincipal Long memberId,
                                                   @RequestBody AddCartRequest request) {
        try {
            cartService.add(memberId, request);
            return ResponseEntity.ok(Map.of("success", true));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @GetMapping
    public List<CartItemResponse> list(@AuthenticationPrincipal Long memberId) {
        return cartService.getCart(memberId);
    }
}