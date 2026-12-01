package com.example.demo.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Map;

@JsonInclude(JsonInclude.Include.ALWAYS)
public record ApiResponse<T>(T data, ApiError error) {

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(data, null);
    }

    public static <T> ApiResponse<T> fail(String code, String message) {
        return new ApiResponse<>(null, new ApiError(code, message, null));
    }

    public static <T> ApiResponse<T> fail(String code, String message, Map<String, String> fields) {
        return new ApiResponse<>(null, new ApiError(code, message, fields));
    }
}
