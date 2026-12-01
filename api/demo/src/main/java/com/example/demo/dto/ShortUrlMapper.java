package com.example.demo.dto;

import com.example.demo.entity.ShortUrl;

public final class ShortUrlMapper {

    private ShortUrlMapper() {
    }

    public static ShortUrlResponse toResponse(ShortUrl entity, String baseUrl) {
        return new ShortUrlResponse(
                entity.getCode(),
                baseUrl + "/" + entity.getCode(),
                entity.getLongUrl(),
                entity.getClickCount(),
                entity.getCreatedAt()
        );
    }
}
