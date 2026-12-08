package com.jejugyul.jeju_gyul_api.cart;

import com.jejugyul.jeju_gyul_api.cart.dto.AddCartRequest;
import com.jejugyul.jeju_gyul_api.cart.dto.CartItemResponse;
import com.jejugyul.jeju_gyul_api.cart.dto.UpdateQuantityRequest;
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

    // 🔥 수량 변경
    @PatchMapping("/{cartItemId}")
    public ResponseEntity<Map<String, Object>> changeQuantity(@AuthenticationPrincipal Long memberId,
                                                              @PathVariable Long cartItemId,
                                                              @RequestBody UpdateQuantityRequest request) {
        try {
            cartService.changeQuantity(memberId, cartItemId, request.quantity());
            return ResponseEntity.ok(Map.of("success", true));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // 🔥 삭제
    @DeleteMapping("/{cartItemId}")
    public ResponseEntity<Map<String, Object>> remove(@AuthenticationPrincipal Long memberId,
                                                      @PathVariable Long cartItemId) {
        try {
            cartService.remove(memberId, cartItemId);
            return ResponseEntity.ok(Map.of("success", true));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }
}