package com.cropdeal.admin;

import com.cropdeal.admin.security.JwtUtil;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private JwtUtil jwtUtil;
    private final String secret = "cropdeal-super-secret-key-must-be-at-least-256-bits-long-for-hs256";

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret", secret);
    }

    @Test
    void validateToken_returnsClaimsForValidToken() {
        String token = Jwts.builder()
                .setSubject("admin@example.com")
                .claim("role", "ADMIN")
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 60000))
                .signWith(Keys.hmacShaKeyFor(secret.getBytes()), SignatureAlgorithm.HS256)
                .compact();

        assertEquals("admin@example.com", jwtUtil.getUsernameFromToken(token));
        assertEquals("ADMIN", jwtUtil.getRoleFromToken(token));
    }

    @Test
    void getUsernameFromToken_returnsNullForInvalidToken() {
        assertNull(jwtUtil.getUsernameFromToken("invalid.token"));
    }

    @Test
    void getRoleFromToken_returnsNullForInvalidToken() {
        assertNull(jwtUtil.getRoleFromToken("invalid.token"));
    }
}
