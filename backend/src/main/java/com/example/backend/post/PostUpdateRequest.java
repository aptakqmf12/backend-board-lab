package com.example.backend.post;
import jakarta.validation.constraints.Size;
// 글 수정 요청 본문. 바꾸지 않을 항목은 보내지 않아도 된다.
public record PostUpdateRequest(
        @Size(min = 1, max = 100, message = "제목은 1~100자로 입력해 주세요.")
        String title,

        @Size(min = 1, max = 5000, message = "내용은 1~5000자로 입력해 주세요.")
        String content
) {
}