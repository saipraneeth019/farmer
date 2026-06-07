package com.cropdeal.auth;

import com.cropdeal.auth.config.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleBadRequest_returnsError() {
        ResponseEntity<Map<String, String>> response =
                handler.handleBadRequest(new IllegalArgumentException("Invalid credentials"));
        assertEquals(400, response.getStatusCode().value());
        assertEquals("Invalid credentials", response.getBody().get("error"));
    }

    @Test
    void handleGeneral_withMessage_returns500() {
        ResponseEntity<Map<String, String>> response =
                handler.handleGeneral(new RuntimeException("Unexpected error"));
        assertEquals(500, response.getStatusCode().value());
        assertEquals("Unexpected error", response.getBody().get("error"));
    }

    @Test
    void handleGeneral_nullMessage_returnsFallback() {
        ResponseEntity<Map<String, String>> response =
                handler.handleGeneral(new RuntimeException());
        assertEquals(500, response.getStatusCode().value());
        assertEquals("Something went wrong", response.getBody().get("error"));
    }
}
