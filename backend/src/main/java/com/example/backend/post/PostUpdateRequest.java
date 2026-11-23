package com.example.backend.post;

// 글 수정 요청 본문. 바꾸지 않을 항목은 보내지 않아도 된다.
public record PostUpdateRequest(String title, String content) {
}