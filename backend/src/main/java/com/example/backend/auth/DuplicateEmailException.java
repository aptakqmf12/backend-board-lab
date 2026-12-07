package com.example.backend.auth;

// 이미 가입된 이메일일 때 던진다. 공통 에러 처리기가 409로 바꾼다.
public class DuplicateEmailException extends RuntimeException {

    public DuplicateEmailException(String email) {
        super("이미 가입된 이메일입니다. email=" + email);
    }
}