package com.example.demo.dto;

/** Service result for create: {@code created} is false when an existing mapping was reused. */
public record CreateShortUrlResult(ShortUrlResponse shortUrl, boolean created) {
}
