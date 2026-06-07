package com.cropdeal.admin;

import com.cropdeal.admin.dto.RatingRequestDTO;
import com.cropdeal.admin.dto.ReportRequestDTO;
import com.cropdeal.admin.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleBadRequest_returnsError() {
        ResponseEntity<Map<String, String>> response =
                handler.handleBadRequest(new IllegalArgumentException("Report not found"));
        assertEquals(400, response.getStatusCode().value());
        assertEquals("Report not found", response.getBody().get("error"));
    }

    @Test
    void handleGeneral_returnsError() {
        ResponseEntity<Map<String, String>> response =
                handler.handleGeneral(new RuntimeException("Unexpected error"));
        assertEquals(500, response.getStatusCode().value());
        assertNotNull(response.getBody().get("error"));
    }

    @Test
    void ratingRequestDTO_gettersSetters() {
        RatingRequestDTO dto = new RatingRequestDTO();
        dto.setDealerId(1L);
        dto.setFarmerId(2L);
        dto.setRating(4);
        dto.setReview("Good dealer");
        assertEquals(1L, dto.getDealerId());
        assertEquals(2L, dto.getFarmerId());
        assertEquals(4, dto.getRating());
        assertEquals("Good dealer", dto.getReview());
    }

    @Test
    void reportRequestDTO_gettersSetters() {
        ReportRequestDTO dto = new ReportRequestDTO();
        dto.setOrderNumber("ORD-001");
        dto.setType("SALE");
        dto.setReportDate(LocalDate.of(2025, 5, 5));
        dto.setSummary("Test report");
        assertEquals("ORD-001", dto.getOrderNumber());
        assertEquals("SALE", dto.getType());
        assertEquals(LocalDate.of(2025, 5, 5), dto.getReportDate());
        assertEquals("Test report", dto.getSummary());
    }
}
