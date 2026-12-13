package com.example.backend.post;

// 작성자가 아닌 사람이 수정·삭제하려 할 때 던진다. 공통 에러 처리기가 403으로 바꾼다.
public class PostForbiddenException extends RuntimeException {

    public PostForbiddenException(Long id) {
        super("이 글을 수정하거나 삭제할 권한이 없습니다. id=" + id);
    }
}