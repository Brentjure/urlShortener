package com.example.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

public record CreateShortUrlRequest(
        @NotBlank(message = "is required")
        @Size(max = 2048, message = "must be at most 2048 characters")
        @URL(regexp = "^(?i)https?://.+", message = "must be a valid http or https URL")
        String longUrl
) {
}
