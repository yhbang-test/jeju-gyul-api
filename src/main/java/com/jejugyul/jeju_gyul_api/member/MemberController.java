package com.jejugyul.jeju_gyul_api.member;

import com.jejugyul.jeju_gyul_api.member.dto.LoginRequest;
import com.jejugyul.jeju_gyul_api.member.dto.LoginResponse;
import com.jejugyul.jeju_gyul_api.member.dto.SignupRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/members")
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    @PostMapping("/signup")
    public ResponseEntity<Map<String, Object>> signup(@RequestBody SignupRequest request) {
        try {
            memberService.signup(request);
            return ResponseEntity.ok(Map.of("success", true));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest request) {
        try {
            LoginResponse res = memberService.login(request);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "token", res.token(),
                    "userName", res.name()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // 로그인한 사람만 호출 가능 (SecurityConfig에서 막혀 있음)
    @GetMapping("/me")
    public Map<String, Object> me(@AuthenticationPrincipal Long memberId) {
        Member member = memberService.findById(memberId);
        return Map.of(
                "id", member.getId(),
                "email", member.getEmail(),
                "name", member.getName());
    }
}