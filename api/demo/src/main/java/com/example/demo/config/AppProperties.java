package com.example.demo.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "app")
public record AppProperties(String baseUrl, int codeLength, List<String> allowedOrigins) {

    public AppProperties {
        if (baseUrl == null || baseUrl.isBlank()) {
            baseUrl = "http://localhost:8088";
        }
        baseUrl = baseUrl.replaceAll("/+$", "");
        if (codeLength <= 0) {
            codeLength = 7;
        }
        if (allowedOrigins == null) {
            allowedOrigins = List.of("http://localhost:5173");
        }
    }
}
