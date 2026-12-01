package com.example.demo.service;

import com.example.demo.config.AppProperties;
import com.example.demo.dto.CreateShortUrlRequest;
import com.example.demo.dto.CreateShortUrlResult;
import com.example.demo.dto.ShortUrlMapper;
import com.example.demo.dto.ShortUrlResponse;
import com.example.demo.entity.ShortUrl;
import com.example.demo.exception.BusinessException;
import com.example.demo.exception.NotFoundException;
import com.example.demo.repository.ShortUrlRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ShortUrlService {

    static final int MAX_CODE_ATTEMPTS = 5;

    private final ShortUrlRepository repository;
    private final CodeGenerator codeGenerator;
    private final AppProperties appProperties;

    /** Stores a code -> long URL mapping, reusing the existing one if this URL was shortened before. */
    @Transactional
    public CreateShortUrlResult create(CreateShortUrlRequest request) {
        String longUrl = request.longUrl().trim();
        rejectSelfReference(longUrl);

        Optional<ShortUrl> existing = repository.findFirstByLongUrl(longUrl);
        if (existing.isPresent()) {
            log.info("Reusing short code {} for an already shortened URL", existing.get().getCode());
            return new CreateShortUrlResult(toResponse(existing.get()), false);
        }

        ShortUrl saved = repository.save(new ShortUrl(newUniqueCode(), longUrl));
        log.info("Created short code {}", saved.getCode());
        return new CreateShortUrlResult(toResponse(saved), true);
    }

    @Transactional(readOnly = true)
    public ShortUrlResponse getByCode(String code) {
        return toResponse(findOrThrow(code));
    }

    /** Looks up the long URL for a code and counts the click. Used by the redirect endpoint. */
    @Transactional
    public String resolve(String code) {
        ShortUrl shortUrl = findOrThrow(code);
        repository.incrementClickCount(shortUrl.getId());
        log.debug("Redirecting {} to {}", code, shortUrl.getLongUrl());
        return shortUrl.getLongUrl();
    }

    private ShortUrl findOrThrow(String code) {
        return repository.findByCode(code)
                .orElseThrow(() -> new NotFoundException("Short URL " + code + " not found"));
    }

    private String newUniqueCode() {
        for (int attempt = 1; attempt <= MAX_CODE_ATTEMPTS; attempt++) {
            String code = codeGenerator.generate();
            if (!repository.existsByCode(code)) {
                return code;
            }
            log.warn("Short code collision on attempt {}", attempt);
        }
        throw new IllegalStateException("Could not generate a unique short code after " + MAX_CODE_ATTEMPTS + " attempts");
    }

    /** A short URL that points at our own host would redirect to itself. */
    private void rejectSelfReference(String longUrl) {
        String ownHost = URI.create(appProperties.baseUrl()).getHost();
        String targetHost;
        try {
            targetHost = URI.create(longUrl).getHost();
        } catch (IllegalArgumentException e) {
            return; // format is already checked by Bean Validation
        }
        if (ownHost != null && ownHost.equalsIgnoreCase(targetHost)) {
            throw new BusinessException("URLs on this shortener's own domain cannot be shortened");
        }
    }

    private ShortUrlResponse toResponse(ShortUrl entity) {
        return ShortUrlMapper.toResponse(entity, appProperties.baseUrl());
    }
}
