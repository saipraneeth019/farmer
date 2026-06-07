package com.cropdeal.eureka;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT, classes = EurekaServerApplication.class)
class EurekaServerApplicationTest {

    @Test
    void contextLoads() {
        // Verify the Eureka server application starts cleanly in the test environment.
    }
}
