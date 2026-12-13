package com.example.backend.common;

import com.example.backend.auth.DuplicateEmailException;
import com.example.backend.post.PostForbiddenException;
import com.example.backend.post.PostNotFoundException;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.security.core.AuthenticationException;

// 모든 Controller에서 던진 예외를 한곳에서 받아 일정한 에러 응답으로 바꾼다.
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 입력 검증 실패 → 400
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException e) {
        List<ErrorResponse.FieldError> errors = e.getBindingResult().getFieldErrors().stream()
                .map(error -> new ErrorResponse.FieldError(error.getField(), error.getDefaultMessage()))
                .toList();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse(400, "입력값이 올바르지 않습니다.", errors));
    }

    // 글 없음 → 404
    @ExceptionHandler(PostNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(PostNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(404, e.getMessage(), List.of()));
    }

    // 이메일 중복 → 409
    @ExceptionHandler(DuplicateEmailException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateEmail(DuplicateEmailException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorResponse(409, e.getMessage(), List.of()));
    }

    // 로그인 실패 → 401
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleLoginFailed(AuthenticationException e) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ErrorResponse(401, "이메일 또는 비밀번호가 올바르지 않습니다.", List.of()));
    }

    // 작성자가 아님 → 403
    @ExceptionHandler(PostForbiddenException.class)
    public ResponseEntity<ErrorResponse> handleForbidden(PostForbiddenException e) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(new ErrorResponse(403, e.getMessage(), List.of()));
    }
}