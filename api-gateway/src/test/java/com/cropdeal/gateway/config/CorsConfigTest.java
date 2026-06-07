package com.cropdeal.gateway.config;

import org.junit.jupiter.api.Test;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsConfigurationSource;

import static org.junit.jupiter.api.Assertions.*;

class CorsConfigTest {

    @Test
    void corsConfigurationSource_appliesExpectedDefaults() {
        CorsConfig config = new CorsConfig();
        CorsConfigurationSource source = config.corsConfigurationSource();

        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/test").build());
        CorsConfiguration cors = source.getCorsConfiguration(exchange);

        assertNotNull(cors);
        assertEquals("*", cors.getAllowedOrigins().get(0));
        assertTrue(cors.getAllowedMethods().contains("*"));
        assertTrue(cors.getAllowedHeaders().contains("*"));
        assertFalse(cors.getAllowCredentials());
        assertEquals(Long.valueOf(3600L), cors.getMaxAge());
    }
}
