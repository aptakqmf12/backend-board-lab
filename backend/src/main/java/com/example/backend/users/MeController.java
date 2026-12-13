package com.example.backend.users;

import com.example.backend.auth.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class MeController {

    private final AuthService authService;

    // 세션에 저장된 로그인 정보로 "나"를 돌려준다. 로그인 안 했으면 Security가 먼저 401로 막는다.
    @GetMapping("/api/me")
    public UserResponse me(Authentication authentication) {
        return authService.me(authentication.getName());
    }
}