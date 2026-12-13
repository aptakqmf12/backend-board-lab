package com.example.backend.post;

import java.net.URI;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PagedModel;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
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
    public ResponseEntity<PostResponse> create(@Valid @RequestBody PostCreateRequest request,  Authentication authentication) {
        Post post = postService.create(request.title(), request.content(),  authentication.getName());
        return ResponseEntity.created(URI.create("/api/posts/" + post.getId())).body(PostResponse.from(post));
    }

    // GET /api/posts/{id} : 글 한 건 조회
    // @PathVariable: 주소의 {id} 부분을 Long으로 받는다.
    @GetMapping("/{id}")
    public PostResponse get(@PathVariable Long id) {
        return PostResponse.from(postService.getPost(id));
    }

    // GET /api/posts?page=0&size=20 : 글 목록 (최신 글 먼저)
    // Page를 그대로 돌려주지 않고 PagedModel로 감싸 content와 page 정보만 응답한다.
    @GetMapping
    public PagedModel<PostResponse> list(@PageableDefault(size = 20, sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        return new PagedModel<>(postService.getPosts(pageable).map(PostResponse::from));
    }

    // PATCH /api/posts/{id} : 글 수정 (보낸 항목만 바뀜)
    @PatchMapping("/{id}")
    public PostResponse update( @PathVariable Long id, @Valid @RequestBody PostUpdateRequest request,  Authentication authentication) {
        return PostResponse.from(postService.update(id, request.title(), request.content(), authentication.getName() ));
    }

    // DELETE /api/posts/{id} : 글 삭제. 돌려줄 내용이 없어서 204 No Content
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id,  Authentication authentication) {
        postService.delete(id,  authentication.getName());
        return ResponseEntity.noContent().build();
    }


}
