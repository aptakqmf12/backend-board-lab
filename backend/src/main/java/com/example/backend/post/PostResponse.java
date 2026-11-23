package com.example.backend.post;

import java.time.LocalDateTime;

// 글 응답 본문. API가 밖으로 내보내는 모양을 엔티티와 따로 정한다.
public record PostResponse(
        Long id,
        String title,
        String content,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    // 엔티티 → 응답 DTO 변환. 어떤 값을 내보낼지 여기서 고른다.
    public static PostResponse from(Post post) {
        return new PostResponse(
                post.getId(),
                post.getTitle(),
                post.getContent(),
                post.getCreatedAt(),
                post.getUpdatedAt()
        );
    }
}