package com.example.backend.common;

import java.util.List;

// 모든 에러 응답의 공통 모양. errors는 입력 검증 실패 때만 채운다.
public record ErrorResponse(
        int status,
        String message,
        List<FieldError> errors
) {

    // 어떤 입력 칸이 왜 틀렸는지
    public record FieldError(String field, String reason) {
    }
}