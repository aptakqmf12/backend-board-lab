package com.example.backend.post;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import com.example.backend.users.User;

// 게시글 엔티티. 이 클래스가 DB의 post 테이블과 1:1로 연결된다.
@Entity
@Getter // getter만 만든다. setter가 없어서 아무 데서나 값을 바꿀 수 없다.
@NoArgsConstructor(access = AccessLevel.PROTECTED) // JPA가 내부적으로 쓰는 빈 생성자. 외부에서는 못 쓰게 숨긴다.
public class Post {

    // 기본 키. 값은 DB가 1, 2, 3… 순서로 자동 생성한다.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // NOT NULL, 최대 100자
    @Column(nullable = false, length = 100)
    private String title;

    // NOT NULL, 최대 5000자
    @Column(nullable = false, length = 5000)
    private String content;

    // 컬럼 이름은 created_at, updated_at으로 자동 변환된다.
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id")
    private User author;

    // 새 글을 만들 때 쓰는 생성자. id와 시각은 저장 시점에 채워진다.
    public Post(String title, String content, User author) {
        this.title = title;
        this.content = content;
        this.author = author;
    }

    // 수정 요청에 값이 있는 항목만 바꾼다. (PATCH는 일부만 고치는 요청)
    public void update(String title, String content) {
        if (title != null) {
            this.title = title;
        }
        if (content != null) {
            this.content = content;
        }
    }

    // INSERT 직전에 자동 실행: 작성·수정 시각을 채운다.
    @PrePersist
    void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }

    // UPDATE 직전에 자동 실행: 수정 시각을 갱신한다.
    @PreUpdate
    void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // 작성자인지 확인한다. String은 ==가 아니라 equals로 비교한다.
    public boolean isWrittenBy(String email) {
        return author.getEmail().equals(email);
    }
}
