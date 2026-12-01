package com.example.demo.service;

import com.example.demo.config.AppProperties;
import com.example.demo.dto.CreateShortUrlRequest;
import com.example.demo.dto.CreateShortUrlResult;
import com.example.demo.entity.ShortUrl;
import com.example.demo.exception.BusinessException;
import com.example.demo.exception.NotFoundException;
import com.example.demo.repository.ShortUrlRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ShortUrlServiceTest {

    private static final String LONG_URL = "https://example.com/a/very/long/path";

    @Mock
    private ShortUrlRepository repository;
    @Mock
    private CodeGenerator codeGenerator;

    private ShortUrlService service;

    @BeforeEach
    void setUp() {
        AppProperties props = new AppProperties("http://localhost:8088/", 7, List.of());
        service = new ShortUrlService(repository, codeGenerator, props);
    }

    @Test
    void create_whenNewUrl_savesMappingAndReturnsFullShortUrl() {
        when(repository.findFirstByLongUrl(LONG_URL)).thenReturn(Optional.empty());
        when(codeGenerator.generate()).thenReturn("aB3xK9z");
        when(repository.existsByCode("aB3xK9z")).thenReturn(false);
        when(repository.save(any(ShortUrl.class))).thenAnswer(inv -> inv.getArgument(0));

        CreateShortUrlResult result = service.create(new CreateShortUrlRequest(LONG_URL));

        assertThat(result.created()).isTrue();
        assertThat(result.shortUrl().code()).isEqualTo("aB3xK9z");
        assertThat(result.shortUrl().shortUrl()).isEqualTo("http://localhost:8088/aB3xK9z");
        assertThat(result.shortUrl().longUrl()).isEqualTo(LONG_URL);
    }

    @Test
    void create_whenUrlAlreadyShortened_reusesExistingCode() {
        when(repository.findFirstByLongUrl(LONG_URL)).thenReturn(Optional.of(new ShortUrl("exist12", LONG_URL)));

        CreateShortUrlResult result = service.create(new CreateShortUrlRequest(LONG_URL));

        assertThat(result.created()).isFalse();
        assertThat(result.shortUrl().code()).isEqualTo("exist12");
        verify(repository, never()).save(any());
    }

    @Test
    void create_whenCodeCollides_retriesWithNewCode() {
        when(repository.findFirstByLongUrl(LONG_URL)).thenReturn(Optional.empty());
        when(codeGenerator.generate()).thenReturn("taken01", "free002");
        when(repository.existsByCode("taken01")).thenReturn(true);
        when(repository.existsByCode("free002")).thenReturn(false);
        when(repository.save(any(ShortUrl.class))).thenAnswer(inv -> inv.getArgument(0));

        CreateShortUrlResult result = service.create(new CreateShortUrlRequest(LONG_URL));

        assertThat(result.shortUrl().code()).isEqualTo("free002");
    }

    @Test
    void create_whenEveryCodeCollides_throws() {
        when(repository.findFirstByLongUrl(LONG_URL)).thenReturn(Optional.empty());
        when(codeGenerator.generate()).thenReturn("taken01");
        when(repository.existsByCode("taken01")).thenReturn(true);

        assertThatThrownBy(() -> service.create(new CreateShortUrlRequest(LONG_URL)))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void create_whenUrlPointsAtOwnDomain_throwsBusinessException() {
        assertThatThrownBy(() -> service.create(new CreateShortUrlRequest("http://localhost:8088/abc1234")))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void resolve_whenCodeExists_returnsLongUrlAndCountsClick() {
        ShortUrl stored = new ShortUrl("aB3xK9z", LONG_URL);
        stored.setId(42L);
        when(repository.findByCode("aB3xK9z")).thenReturn(Optional.of(stored));

        assertThat(service.resolve("aB3xK9z")).isEqualTo(LONG_URL);
        verify(repository).incrementClickCount(42L);
    }

    @Test
    void resolve_whenCodeUnknown_throwsNotFound() {
        when(repository.findByCode("nope123")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.resolve("nope123")).isInstanceOf(NotFoundException.class);
    }
}
