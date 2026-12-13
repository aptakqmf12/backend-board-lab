package com.example.backend.auth;

import com.example.backend.users.User;
import com.example.backend.users.UserRepository;
import com.example.backend.users.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public User signup(SignupRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateEmailException(request.email());
        }
        // 비밀번호 해싱 로직
        String hashed = passwordEncoder.encode(request.password());
        // User에는 비밀번호 원문이 아닌 hashed를 전달
        return userRepository.save(new User(request.email(), hashed, request.nickname()));
    }

    @Transactional(readOnly = true)
    public UserResponse me(String email) {
        return userRepository.findByEmail(email)
                .map(UserResponse::from)
                .orElseThrow(() -> new IllegalStateException("로그인한 사용자가 없습니다. email=" + email));
    }
}