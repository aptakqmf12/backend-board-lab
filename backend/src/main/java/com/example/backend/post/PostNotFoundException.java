package com.example.backend.post;

// 요청한 글이 없을 때 던지는 예외. 공통 에러 처리기가 404로 바꾼다.
public class PostNotFoundException extends RuntimeException {

    public PostNotFoundException(Long id) {
        super("글이 없습니다. id=" + id);
    }
}