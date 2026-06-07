package com.cropdeal.transaction;

import com.cropdeal.transaction.dto.PaymentRequestDTO;
import com.cropdeal.transaction.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleBadRequest_returnsError() {
        ResponseEntity<Map<String, String>> response =
                handler.handleBadRequest(new IllegalArgumentException("Payment not found"));
        assertEquals(400, response.getStatusCode().value());
        assertEquals("Payment not found", response.getBody().get("error"));
    }

    @Test
    void handleGeneral_returns500() {
        ResponseEntity<Map<String, String>> response =
                handler.handleGeneral(new RuntimeException("Unexpected error"));
        assertEquals(500, response.getStatusCode().value());
        assertEquals("Something went wrong", response.getBody().get("error"));
    }

    @Test
    void paymentRequestDTO_gettersSetters() {
        PaymentRequestDTO dto = new PaymentRequestDTO();
        dto.setFarmerId(1L);
        dto.setFarmerName("Ravi");
        dto.setDealerId(2L);
        dto.setDealerName("Suresh");
        dto.setCropType("Tomato");
        dto.setQuantity(50.0);
        dto.setAmount(BigDecimal.valueOf(5000));
        assertEquals(1L, dto.getFarmerId());
        assertEquals("Ravi", dto.getFarmerName());
        assertEquals(2L, dto.getDealerId());
        assertEquals("Suresh", dto.getDealerName());
        assertEquals("Tomato", dto.getCropType());
        assertEquals(50.0, dto.getQuantity());
        assertEquals(BigDecimal.valueOf(5000), dto.getAmount());
    }
}
