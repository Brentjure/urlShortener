package com.example.demo.service;

import com.example.demo.config.AppProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;

/** Generates random Base62 codes (0-9, A-Z, a-z). 7 characters gives 62^7, about 3.5 trillion codes. */
@Component
@RequiredArgsConstructor
public class CodeGenerator {

    private static final String ALPHABET = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final AppProperties appProperties;

    public String generate() {
        StringBuilder sb = new StringBuilder(appProperties.codeLength());
        for (int i = 0; i < appProperties.codeLength(); i++) {
            sb.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
        }
        return sb.toString();
    }
}
