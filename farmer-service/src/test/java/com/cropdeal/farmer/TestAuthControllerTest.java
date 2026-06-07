package com.cropdeal.farmer;

import com.cropdeal.farmer.controller.TestAuthController;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TestAuthControllerTest {

    private final TestAuthController controller = new TestAuthController();

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void checkAuthentication_noAuth_returnsNotAuthenticated() {
        SecurityContextHolder.clearContext();
        String result = controller.checkAuthentication();
        assertTrue(result.contains("NOT AUTHENTICATED"));
    }

    @Test
    void checkAuthentication_anonymousUser_returnsNotAuthenticated() {
        var token = new UsernamePasswordAuthenticationToken(
                "anonymousUser", null, List.of());
        SecurityContextHolder.getContext().setAuthentication(token);
        String result = controller.checkAuthentication();
        assertTrue(result.contains("NOT AUTHENTICATED"));
    }

    @Test
    void checkAuthentication_authenticated_returnsUserInfo() {
        var token = new UsernamePasswordAuthenticationToken(
                "farmer1@gmail.com", null,
                List.of(new SimpleGrantedAuthority("ROLE_FARMER")));
        SecurityContextHolder.getContext().setAuthentication(token);
        String result = controller.checkAuthentication();
        assertTrue(result.contains("AUTHENTICATED"));
        assertTrue(result.contains("farmer1@gmail.com"));
    }

    @Test
    void publicEndpoint_returnsMessage() {
        assertEquals("This is a public endpoint (should work without auth)", controller.publicEndpoint());
    }

    @Test
    void protectedEndpoint_returnsMessage() {
        assertEquals("This is a protected endpoint (should require auth)", controller.protectedEndpoint());
    }
}
