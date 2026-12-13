package com.example.backend.post;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.util.Optional;

import com.example.backend.users.User;
import com.example.backend.users.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

// PostService만 따로 검사한다. DB 대신 가짜(mock) PostRepository를 넣는다.
@ExtendWith(MockitoExtension.class)
class PostServiceTest {

    @Mock
    private PostRepository postRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private PostService postService;

    @Test
    @DisplayName("없는 글을 조회하면 PostNotFoundException이 난다")
    void getPost_notFound() {
        // given: 999번 글은 없다고 가정
        when(postRepository.findById(999L)).thenReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> postService.getPost(999L))
                .isInstanceOf(PostNotFoundException.class);
    }

    @Test
    @DisplayName("수정할 때 제목만 보내면 제목만 바뀌고 내용은 그대로다")
    void update_onlyTitle() {
        User author = new User("a@test.com", "hashed", "에이");

        // given: 1번 글이 있다고 가정
        Post post = new Post("old title", "old content", author);
        when(postRepository.findById(1L)).thenReturn(Optional.of(post));

        // when: 제목만 보내고 내용은 null
        Post updated = postService.update(1L, "new title", null, "a@test.com");

        // then
        assertThat(updated.getTitle()).isEqualTo("new title");
        assertThat(updated.getContent()).isEqualTo("old content");
    }
}