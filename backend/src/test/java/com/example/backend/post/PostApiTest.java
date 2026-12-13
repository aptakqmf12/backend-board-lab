package com.example.backend.post;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.backend.users.User;
import com.example.backend.users.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import org.springframework.security.test.context.support.WithMockUser;

// 서버 전체를 띄우고 실제 HTTP 요청처럼 API를 검사한다. DB는 H2를 그대로 쓴다.
@SpringBootTest
@ActiveProfiles("test")
class PostApiTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        // 테스트에도 spring security 추가
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();

        if (!userRepository.existsByEmail("writer@test.com")) {
            userRepository.save(new User("writer@test.com", "hashed", "작성자"));
        }
    }


    @Test
    @WithMockUser(username = "writer@test.com")
    @DisplayName("글을 작성한 뒤 조회하면 같은 제목이 나온다")
    void createThenGet() throws Exception {
        String location = mockMvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"first post\",\"content\":\"hello\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location");

        mockMvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("first post"))
                .andExpect(jsonPath("$.content").value("hello"));
    }

    @Test
    @DisplayName("제목 없이 작성하면 400과 함께 title 에러가 온다")
    @WithMockUser(username = "writer@test.com")
    void createWithoutTitle() throws Exception {
        mockMvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\":\"no title\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("title"));
    }

    @Test
    @DisplayName("로그인하지 않고 글을 쓰면 401이 온다")
    void createWithoutLogin() throws Exception {
        mockMvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"t\",\"content\":\"c\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("없는 글을 조회하면 404가 온다")
    void getNotFound() throws Exception {
        mockMvc.perform(get("/api/posts/999999"))
                .andExpect(status().isNotFound());
    }
}