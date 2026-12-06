package com.example.backend.users;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "users") // 테이블과 엔티티명이 달라서 짝지어주는것. user는 예약어라서 users로 보통 우회해서 씀
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    // BCrypt 해시가 들어간다. 원래 비밀번호는 저장하지 않는다.
    @Column(nullable = false)
    private String password;

    @Column(nullable = false, length = 30)
    private String nickname;

    private LocalDateTime createdAt;

    public User(String email, String password, String nickname) {
        this.email = email;
        this.password = password;
        this.nickname = nickname;
    }

    @PrePersist
    void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}