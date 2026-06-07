package com.cropdeal.admin;

import com.cropdeal.admin.config.SecurityConfig;
import com.cropdeal.admin.filter.JwtAuthFilter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.security.web.SecurityFilterChain;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = SecurityConfigTest.TestConfig.class, webEnvironment = SpringBootTest.WebEnvironment.NONE)
class SecurityConfigTest {

    @Configuration
    @Import(SecurityConfig.class)
    static class TestConfig {
    }

    @MockBean
    private JwtAuthFilter jwtAuthFilter;

    @Autowired
    private SecurityFilterChain securityFilterChain;

    @Test
    void securityFilterChainBeanLoads() {
        assertNotNull(securityFilterChain);
    }
}
