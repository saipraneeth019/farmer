package com.cropdeal.farmer;

import com.cropdeal.farmer.dto.CropListingRequestDTO;
import com.cropdeal.farmer.dto.FarmerRequestDTO;
import com.cropdeal.farmer.dto.FarmerResponseDTO;
import com.cropdeal.farmer.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleValidation_returnsFieldErrors() {
        org.springframework.validation.BeanPropertyBindingResult bindingResult =
                new org.springframework.validation.BeanPropertyBindingResult(new Object(), "farmerRequestDTO");
        bindingResult.addError(new org.springframework.validation.FieldError(
                "farmerRequestDTO", "email", "Invalid email format"));
        bindingResult.addError(new org.springframework.validation.FieldError(
                "farmerRequestDTO", "phone", "Phone must be 10 digits"));
        org.springframework.web.bind.MethodArgumentNotValidException ex =
                new org.springframework.web.bind.MethodArgumentNotValidException(null, bindingResult);
        ResponseEntity<Map<String, String>> response = handler.handleValidation(ex);
        assertEquals(400, response.getStatusCode().value());
        assertEquals("Invalid email format", response.getBody().get("email"));
        assertEquals("Phone must be 10 digits", response.getBody().get("phone"));
    }

    @Test
    void handleBadRequest_returnsError() {
        ResponseEntity<Map<String, String>> response =
                handler.handleBadRequest(new IllegalArgumentException("Farmer not found"));
        assertEquals(400, response.getStatusCode().value());
        assertEquals("Farmer not found", response.getBody().get("error"));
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
        assertEquals("Unexpected error", response.getBody().get("error"));
    }

    @Test
    void handleGeneral_nullMessage_returns500() {
        ResponseEntity<Map<String, String>> response =
                handler.handleGeneral(new RuntimeException());
        assertEquals(500, response.getStatusCode().value());
        assertEquals("Internal server error", response.getBody().get("error"));
    }

    @Test
    void farmerRequestDTO_gettersSetters() {
        FarmerRequestDTO dto = new FarmerRequestDTO();
        dto.setName("Ravi");
        dto.setEmail("ravi@test.com");
        dto.setPhone("9876543210");
        dto.setLocation("Bangalore");
        dto.setCropType("Tomato");
        dto.setAccountNumber("ACC001");

        assertEquals("Ravi", dto.getName());
        assertEquals("ravi@test.com", dto.getEmail());
        assertEquals("9876543210", dto.getPhone());
        assertEquals("Bangalore", dto.getLocation());
        assertEquals("Tomato", dto.getCropType());
        assertEquals("ACC001", dto.getAccountNumber());
    }

    @Test
    void farmerResponseDTO_gettersSetters() {
        FarmerResponseDTO dto = new FarmerResponseDTO(1L, "Ravi", "ravi@test.com",
                "9876543210", "Bangalore", "Tomato", "ACC001", true);

        assertEquals(1L, dto.getId());
        assertEquals("Ravi", dto.getName());
        assertEquals("ravi@test.com", dto.getEmail());
        assertEquals("9876543210", dto.getPhone());
        assertEquals("Bangalore", dto.getLocation());
        assertEquals("Tomato", dto.getCropType());
        assertEquals("ACC001", dto.getAccountNumber());
        assertTrue(dto.isActive());
    }

    @Test
    void farmerResponseDTO_setters() {
        FarmerResponseDTO dto = new FarmerResponseDTO();
        dto.setId(2L);
        dto.setName("Alice");
        dto.setEmail("alice@test.com");
        dto.setPhone("9999999999");
        dto.setLocation("Chennai");
        dto.setCropType("Potato");
        dto.setAccountNumber("ACC002");
        dto.setActive(false);

        assertEquals(2L, dto.getId());
        assertEquals("Alice", dto.getName());
        assertFalse(dto.isActive());
    }

    @Test
    void cropListingRequestDTO_gettersSetters() {
        CropListingRequestDTO dto = new CropListingRequestDTO();
        dto.setCropCategory("Vegetables");
        dto.setCropName("Tomato");
        dto.setQuantity(100.0);
        dto.setUnit("kg");
        dto.setLocation("Bangalore");
        dto.setFarmerId(1L);

        assertEquals("Vegetables", dto.getCropCategory());
        assertEquals("Tomato", dto.getCropName());
        assertEquals(100.0, dto.getQuantity());
        assertEquals("kg", dto.getUnit());
        assertEquals("Bangalore", dto.getLocation());
        assertEquals(1L, dto.getFarmerId());
    }
}
