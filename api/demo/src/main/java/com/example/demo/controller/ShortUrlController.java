package com.example.demo.controller;

import com.example.demo.dto.ApiResponse;
import com.example.demo.dto.CreateShortUrlRequest;
import com.example.demo.dto.CreateShortUrlResult;
import com.example.demo.dto.ShortUrlResponse;
import com.example.demo.service.ShortUrlService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/short-urls")
@RequiredArgsConstructor
public class ShortUrlController {

    private final ShortUrlService service;

    /** 201 when a new short URL is created, 200 when an existing one is returned. */
    @PostMapping
    public ResponseEntity<ApiResponse<ShortUrlResponse>> create(@Valid @RequestBody CreateShortUrlRequest request) {
        CreateShortUrlResult result = service.create(request);
        HttpStatus status = result.created() ? HttpStatus.CREATED : HttpStatus.OK;
        return ResponseEntity.status(status).body(ApiResponse.ok(result.shortUrl()));
    }

    @GetMapping("/{code}")
    public ApiResponse<ShortUrlResponse> get(@PathVariable String code) {
        return ApiResponse.ok(service.getByCode(code));
    }
}
