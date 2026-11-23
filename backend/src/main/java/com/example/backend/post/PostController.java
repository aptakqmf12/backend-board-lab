package com.example.backend.post;

import java.net.URI;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// 게시글 API의 입구. HTTP 요청을 받아 Service에 넘기고 응답을 돌려준다.
@RestController
@RequestMapping("/api/posts") // 이 클래스의 모든 API 주소 앞에 붙는 공통 경로
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    // POST /api/posts : 글 작성
    // @RequestBody: 요청 본문 JSON을 PostCreateRequest로 바꿔 받는다.
    // 응답은 201 Created + Location 헤더(새 글 주소) + 저장된 글
    @PostMapping
    public ResponseEntity<Post> create(@RequestBody PostCreateRequest request) {
        Post post = postService.create(request.title(), request.content());
        return ResponseEntity.created(URI.create("/api/posts/" + post.getId())).body(post);
    }

    // GET /api/posts/{id} : 글 한 건 조회
    // @PathVariable: 주소의 {id} 부분을 Long으로 받는다.
    @GetMapping("/{id}")
    public Post get(@PathVariable Long id) {
        return postService.getPost(id);
    }
}
