package com.example.backend.post;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// 글 작성 요청 본문(JSON)을 받는 객체.
// 엔티티 대신 따로 둔 이유: Post는 setter와 공개 빈 생성자가 없어 JSON을 바로 넣을 수 없고,
// 클라이언트가 id, createdAt 같은 값을 마음대로 보내지 못하게 막기 위해서다.
public record PostCreateRequest(
        @NotBlank(message = "제목을 입력해주세요")
        @Size(max = 100, message = "제목은 100자 이내로.")
        String title,

        @NotBlank(message = "내용을 입력해주세요")
        @Size(max = 5000, message = "내용은 5000자 이내로.")
        String content
) {

}
