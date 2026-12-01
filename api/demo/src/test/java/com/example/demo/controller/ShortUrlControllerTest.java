package com.example.demo.controller;

import com.example.demo.dto.CreateShortUrlResult;
import com.example.demo.dto.ShortUrlResponse;
import com.example.demo.exception.NotFoundException;
import com.example.demo.service.ShortUrlService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({ShortUrlController.class, RedirectController.class})
class ShortUrlControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ShortUrlService service;

    private final ShortUrlResponse response = new ShortUrlResponse(
            "aB3xK9z", "http://localhost:8088/aB3xK9z", "https://example.com/long", 0, LocalDateTime.now());

    @Test
    void create_whenNew_returns201WithShortUrl() throws Exception {
        when(service.create(any())).thenReturn(new CreateShortUrlResult(response, true));

        mockMvc.perform(post("/api/short-urls")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"longUrl\":\"https://example.com/long\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.shortUrl").value("http://localhost:8088/aB3xK9z"))
                .andExpect(jsonPath("$.error").isEmpty());
    }

    @Test
    void create_whenAlreadyShortened_returns200() throws Exception {
        when(service.create(any())).thenReturn(new CreateShortUrlResult(response, false));

        mockMvc.perform(post("/api/short-urls")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"longUrl\":\"https://example.com/long\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void create_whenUrlInvalid_returns400WithFieldError() throws Exception {
        mockMvc.perform(post("/api/short-urls")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"longUrl\":\"javascript:alert(1)\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.error.fields.longUrl").exists());
    }

    @Test
    void create_whenUrlBlank_returns400() throws Exception {
        mockMvc.perform(post("/api/short-urls")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"longUrl\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.fields.longUrl").exists());
    }

    @Test
    void redirect_whenCodeExists_returns302WithLocation() throws Exception {
        when(service.resolve("aB3xK9z")).thenReturn("https://example.com/long");

        mockMvc.perform(get("/aB3xK9z"))
                .andExpect(status().isFound())
                .andExpect(header().string("Location", "https://example.com/long"));
    }

    @Test
    void redirect_whenCodeUnknown_returns404() throws Exception {
        when(service.resolve("nope123")).thenThrow(new NotFoundException("Short URL nope123 not found"));

        mockMvc.perform(get("/nope123"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code").value("NOT_FOUND"));
    }
}
