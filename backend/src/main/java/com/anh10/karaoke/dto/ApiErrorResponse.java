package com.anh10.karaoke.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Cấu trúc lỗi HTTP chuẩn toàn hệ thống.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApiErrorResponse {

    private int status;
    private String message;

    @Builder.Default
    private Map<String, String> errors = new LinkedHashMap<>();

    private String timestamp;

    public static ApiErrorResponse of(int status, String message, Map<String, String> errors) {
        return ApiErrorResponse.builder()
                .status(status)
                .message(message)
                .errors(errors != null ? errors : new LinkedHashMap<>())
                .timestamp(java.time.OffsetDateTime.now().toString())
                .build();
    }

    public static ApiErrorResponse of(int status, String message) {
        return of(status, message, new LinkedHashMap<>());
    }
}
