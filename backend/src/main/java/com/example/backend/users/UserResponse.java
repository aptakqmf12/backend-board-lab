package com.example.backend.users;

// 사용자 응답. 엔티티에 있는 password는 일부러 빼다.
public record UserResponse(Long id, String email, String nickname) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getEmail(), user.getNickname());
    }
}