package com.cropdeal.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT, classes = ApiGatewayApplication.class)
class ApiGatewayApplicationTest {

    @Test
    void contextLoads() {
        // Spring Boot context should start without errors for the API gateway module.
    }
}
