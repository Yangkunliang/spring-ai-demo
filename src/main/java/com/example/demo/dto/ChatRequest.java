package com.example.demo.dto;

/**
 * 聊天请求DTO
 */
public record ChatRequest(
        String message,
        String model,
        Double temperature
) {
}