package com.cropdeal.auth;

import com.cropdeal.auth.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret",
                "cropdeal-super-secret-key-must-be-at-least-256-bits-long-for-hs256");
        ReflectionTestUtils.setField(jwtUtil, "expirationMs", 86400000L);
    }

    @Test
    void generateToken_and_extractEmail() {
        String token = jwtUtil.generateToken("farmer@test.com", "FARMER");
        assertNotNull(token);
        assertEquals("farmer@test.com", jwtUtil.extractEmail(token));
    }

    @Test
    void generateToken_and_extractRole() {
        String token = jwtUtil.generateToken("dealer@test.com", "DEALER");
        assertEquals("DEALER", jwtUtil.extractRole(token));
    }

    @Test
    void validateToken_validToken_returnsTrue() {
        String token = jwtUtil.generateToken("admin@test.com", "ADMIN");
        assertTrue(jwtUtil.validateToken(token));
    }

    @Test
    void validateToken_invalidToken_returnsFalse() {
        assertFalse(jwtUtil.validateToken("invalid.token.here"));
    }

    @Test
    void validateToken_emptyToken_returnsFalse() {
        assertFalse(jwtUtil.validateToken(""));
    }
}
