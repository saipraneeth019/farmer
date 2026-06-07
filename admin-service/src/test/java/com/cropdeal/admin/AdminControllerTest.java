package com.cropdeal.admin;

import com.cropdeal.admin.controller.AdminController;
import com.cropdeal.admin.model.AdminReport;
import com.cropdeal.admin.model.DealerRating;
import com.cropdeal.admin.repository.AdminReportRepository;
import com.cropdeal.admin.repository.DealerRatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminControllerTest {

    @Mock private AdminReportRepository reportRepository;
    @Mock private DealerRatingRepository ratingRepository;
    @InjectMocks private AdminController adminController;

    private AdminReport report;
    private DealerRating rating;

    @BeforeEach
    void setUp() {
        report = new AdminReport();
        report.setId(1L);
        report.setOrderNumber("ORD-001");
        report.setType("SALE");
        report.setReportDate(LocalDate.now());
        report.setSummary("Test report");
        report.setGeneratedBy("admin");

        rating = new DealerRating();
        rating.setId(1L);
        rating.setDealerId(1L);
        rating.setFarmerId(1L);
        rating.setRating(4);
        rating.setReview("Good dealer");
    }

    @Test
    void createReport_success() {
        when(reportRepository.save(any(AdminReport.class))).thenReturn(report);
        ResponseEntity<AdminReport> response = adminController.createReport(report);
        assertEquals(200, response.getStatusCode().value());
        assertEquals("ORD-001", response.getBody().getOrderNumber());
        verify(reportRepository).save(any(AdminReport.class));
    }

    @Test
    void getReports_noFilter_returnsAll() {
        when(reportRepository.findAll()).thenReturn(List.of(report));
        ResponseEntity<List<AdminReport>> response = adminController.getReports(null, null, null, null);
        assertEquals(200, response.getStatusCode().value());
        assertEquals(1, response.getBody().size());
    }

    @Test
    void getReports_filterByOrderNumber() {
        when(reportRepository.findByOrderNumber("ORD-001")).thenReturn(List.of(report));
        ResponseEntity<List<AdminReport>> response = adminController.getReports("ORD-001", null, null, null);
        assertEquals(1, response.getBody().size());
    }

    @Test
    void getReports_filterByType() {
        when(reportRepository.findByType("SALE")).thenReturn(List.of(report));
        ResponseEntity<List<AdminReport>> response = adminController.getReports(null, "SALE", null, null);
        assertEquals(1, response.getBody().size());
    }

    @Test
    void getReports_filterByDateRange() {
        LocalDate from = LocalDate.of(2025, 1, 1);
        LocalDate to = LocalDate.of(2025, 12, 31);
        when(reportRepository.findByReportDateBetween(from, to)).thenReturn(List.of(report));
        ResponseEntity<List<AdminReport>> response = adminController.getReports(null, null, from, to);
        assertEquals(1, response.getBody().size());
    }

    @Test
    void getReports_onlyFromDate_returnsAll() {
        when(reportRepository.findAll()).thenReturn(List.of(report));
        ResponseEntity<List<AdminReport>> response = adminController.getReports(null, null, LocalDate.now(), null);
        assertEquals(1, response.getBody().size());
    }

    @Test
    void addRating_success() {
        when(ratingRepository.save(any(DealerRating.class))).thenReturn(rating);
        ResponseEntity<DealerRating> response = adminController.addRating(rating);
        assertEquals(200, response.getStatusCode().value());
        assertEquals(4, response.getBody().getRating());
        verify(ratingRepository).save(any(DealerRating.class));
    }

    @Test
    void getAllRatings_success() {
        when(ratingRepository.findAll()).thenReturn(List.of(rating));
        ResponseEntity<List<DealerRating>> response = adminController.getAllRatings();
        assertEquals(200, response.getStatusCode().value());
        assertEquals(1, response.getBody().size());
    }

    @Test
    void getAllRatings_empty() {
        when(ratingRepository.findAll()).thenReturn(List.of());
        ResponseEntity<List<DealerRating>> response = adminController.getAllRatings();
        assertTrue(response.getBody().isEmpty());
    }

    @Test
    void getRatingsForDealer_success() {
        when(ratingRepository.findByDealerId(1L)).thenReturn(List.of(rating));
        ResponseEntity<List<DealerRating>> response = adminController.getRatingsForDealer(1L);
        assertEquals(200, response.getStatusCode().value());
        assertEquals(1, response.getBody().size());
        assertEquals("Good dealer", response.getBody().get(0).getReview());
    }

    @Test
    void getRatingsForDealer_empty() {
        when(ratingRepository.findByDealerId(99L)).thenReturn(List.of());
        ResponseEntity<List<DealerRating>> response = adminController.getRatingsForDealer(99L);
        assertTrue(response.getBody().isEmpty());
    }

    @Test
    void health_returnsRunning() {
        ResponseEntity<Map<String, String>> response = adminController.health();
        assertEquals(200, response.getStatusCode().value());
        assertEquals("Admin service running", response.getBody().get("status"));
    }

    @Test
    void adminReport_gettersSetters() {
        AdminReport r = new AdminReport();
        r.setId(1L);
        r.setOrderNumber("ORD-002");
        r.setType("PAYMENT");
        r.setReportDate(LocalDate.of(2025, 6, 1));
        r.setGeneratedBy("admin");
        r.setSummary("Payment report");
        assertEquals(1L, r.getId());
        assertEquals("ORD-002", r.getOrderNumber());
        assertEquals("PAYMENT", r.getType());
        assertEquals(LocalDate.of(2025, 6, 1), r.getReportDate());
        assertEquals("admin", r.getGeneratedBy());
        assertEquals("Payment report", r.getSummary());
    }

    @Test
    void dealerRating_gettersSetters() {
        DealerRating dr = new DealerRating();
        dr.setId(2L);
        dr.setDealerId(5L);
        dr.setFarmerId(3L);
        dr.setRating(5);
        dr.setReview("Excellent");
        assertEquals(2L, dr.getId());
        assertEquals(5L, dr.getDealerId());
        assertEquals(3L, dr.getFarmerId());
        assertEquals(5, dr.getRating());
        assertEquals("Excellent", dr.getReview());
    }
}
