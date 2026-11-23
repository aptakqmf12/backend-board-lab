package com.example.backend.post;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// 게시글 비즈니스 로직. Controller와 Repository 사이에서 규칙과 트랜잭션을 맡는다.
@Service // Spring이 이 클래스의 객체를 하나 만들어 관리한다(빈 등록).
@RequiredArgsConstructor // final 필드를 받는 생성자를 만든다. Spring이 여기에 Repository를 넣어 준다(의존성 주입).
@Transactional(readOnly = true) // 기본은 읽기 전용 트랜잭션. 저장하는 메서드만 따로 풀어 준다.
public class PostService {

    private final PostRepository postRepository;

    // 글 저장. 쓰기 작업이라 readOnly가 아닌 트랜잭션을 쓴다.
    @Transactional
    public Post create(String title, String content) {
        return postRepository.save(new Post(title, content));
    }

    // 글 한 건 조회. 없으면 예외를 던진다. (지금은 500, 1단계 6번에서 404로 바꿀 예정)
    public Post getPost(Long id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("글이 없습니다. id=" + id));
    }
}
