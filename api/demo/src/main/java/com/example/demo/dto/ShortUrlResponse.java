package com.example.demo.dto;

import java.time.LocalDateTime;

public record ShortUrlResponse(
        String code,
        String shortUrl,
        String longUrl,
        long clickCount,
        LocalDateTime createdAt
) {
}
