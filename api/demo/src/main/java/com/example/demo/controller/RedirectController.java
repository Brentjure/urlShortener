package com.example.demo.controller;

import com.example.demo.service.ShortUrlService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

/**
 * Serves the short links themselves: GET /{code} -> 302 with Location: longUrl.
 * Deliberately has no /api prefix and no JSON envelope, because browsers follow it directly.
 * 302 (not 301) so browsers don't cache it and every click reaches us.
 */
@RestController
@RequiredArgsConstructor
public class RedirectController {

    private final ShortUrlService service;

    @GetMapping("/{code:[0-9A-Za-z]{4,16}}")
    public ResponseEntity<Void> redirect(@PathVariable String code) {
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(service.resolve(code)))
                .build();
    }
}
