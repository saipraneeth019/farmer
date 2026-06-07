package com.cropdeal.dealer;

import com.cropdeal.dealer.dto.DealerRequestDTO;
import com.cropdeal.dealer.dto.DealerResponseDTO;
import com.cropdeal.dealer.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleBadRequest_returnsError() {
        ResponseEntity<Map<String, String>> response =
                handler.handleBadRequest(new IllegalArgumentException("Dealer not found"));
        assertEquals(400, response.getStatusCode().value());
        assertEquals("Dealer not found", response.getBody().get("error"));
    }

    @Test
    void handleDuplicate_returns409() {
        ResponseEntity<Map<String, String>> response =
                handler.handleDuplicate(new DataIntegrityViolationException("email constraint"));
        assertEquals(409, response.getStatusCode().value());
        assertTrue(response.getBody().get("error").contains("Email already registered"));
    }

    @Test
    void handleGeneral_returns500() {
        ResponseEntity<Map<String, String>> response =
                handler.handleGeneral(new RuntimeException("Unexpected error"));
        assertEquals(500, response.getStatusCode().value());
        assertNotNull(response.getBody().get("error"));
    }

    @Test
    void dealerRequestDTO_gettersSetters() {
        DealerRequestDTO dto = new DealerRequestDTO();
        dto.setName("Suresh");
        dto.setEmail("suresh@test.com");
        dto.setPassword("pass123");
        dto.setPhone("9123456789");
        dto.setLocation("Chennai");
        dto.setSubscribedCropType("Tomato");
        dto.setAccountNumber("ACC002");
        assertEquals("Suresh", dto.getName());
        assertEquals("suresh@test.com", dto.getEmail());
        assertEquals("pass123", dto.getPassword());
        assertEquals("9123456789", dto.getPhone());
        assertEquals("Chennai", dto.getLocation());
        assertEquals("Tomato", dto.getSubscribedCropType());
        assertEquals("ACC002", dto.getAccountNumber());
    }

    @Test
    void dealerResponseDTO_allArgsConstructor() {
        DealerResponseDTO dto = new DealerResponseDTO(1L, "Suresh", "suresh@test.com",
                "9123456789", "Chennai", "Tomato", "ACC002", true);
        assertEquals(1L, dto.getId());
        assertEquals("Suresh", dto.getName());
        assertEquals("suresh@test.com", dto.getEmail());
        assertEquals("9123456789", dto.getPhone());
        assertEquals("Chennai", dto.getLocation());
        assertEquals("Tomato", dto.getSubscribedCropType());
        assertEquals("ACC002", dto.getAccountNumber());
        assertTrue(dto.isActive());
    }

    @Test
    void dealerResponseDTO_setters() {
        DealerResponseDTO dto = new DealerResponseDTO();
        dto.setId(2L);
        dto.setName("Bob");
        dto.setEmail("bob@test.com");
        dto.setPhone("9999999999");
        dto.setLocation("Mumbai");
        dto.setSubscribedCropType("Rice");
        dto.setAccountNumber("ACC003");
        dto.setActive(false);
        assertEquals(2L, dto.getId());
        assertEquals("Bob", dto.getName());
        assertEquals("bob@test.com", dto.getEmail());
        assertFalse(dto.isActive());
        assertEquals("Rice", dto.getSubscribedCropType());
    }
}
