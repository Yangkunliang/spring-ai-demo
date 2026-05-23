package com.example.demo.dto;

import java.time.LocalDateTime;

/**
 * 聊天响应DTO
 */
public record ChatResponse(
        String response,
        String model,
        Long promptTokens,
        Long completionTokens,
        LocalDateTime timestamp
) {
}