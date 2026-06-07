package com.cropdeal.transaction;

import com.cropdeal.transaction.config.CorsConfig;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

import static org.junit.jupiter.api.Assertions.*;

class CorsConfigTest {

    @Test
    void corsConfigurationSource_registersExpectedCorsSettings() {
        CorsConfig config = new CorsConfig();
        CorsConfigurationSource source = config.corsConfigurationSource();

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/payments");
        CorsConfiguration cors = source.getCorsConfiguration(request);

        assertNotNull(cors);
        assertEquals("*", cors.getAllowedOrigins().get(0));
        assertTrue(cors.getAllowedMethods().contains("PATCH"));
        assertTrue(cors.getAllowedHeaders().contains("*"));
        assertFalse(cors.getAllowCredentials());
        assertEquals(Long.valueOf(3600L), cors.getMaxAge());
    }
}
