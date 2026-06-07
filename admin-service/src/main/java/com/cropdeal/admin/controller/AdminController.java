package com.cropdeal.admin.controller;

import com.cropdeal.admin.model.AdminReport;
import com.cropdeal.admin.model.DealerRating;
import com.cropdeal.admin.repository.AdminReportRepository;
import com.cropdeal.admin.repository.DealerRatingRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@Tag(name = "Admin", description = "Reports, ratings and admin panel")
public class AdminController {

    private static final Logger logger = LoggerFactory.getLogger(AdminController.class);

    private final AdminReportRepository reportRepository;
    private final DealerRatingRepository ratingRepository;

    public AdminController(AdminReportRepository reportRepository, DealerRatingRepository ratingRepository) {
        this.reportRepository = reportRepository;
        this.ratingRepository = ratingRepository;
    }

    @Operation(summary = "Create an admin report")
    @PostMapping("/reports")
    public ResponseEntity<AdminReport> createReport(@RequestBody AdminReport report) {
        AdminReport saved = reportRepository.save(report);
        logger.info("Admin report created: {}", saved.getId());
        return ResponseEntity.ok(saved);
    }

    @Operation(summary = "Get reports filtered by orderNumber, type or date range")
    @GetMapping("/reports")
    public ResponseEntity<List<AdminReport>> getReports(
            @RequestParam(required = false) String orderNumber,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {

        if (orderNumber != null) return ResponseEntity.ok(reportRepository.findByOrderNumber(orderNumber));
        if (type != null) return ResponseEntity.ok(reportRepository.findByType(type));
        if (from != null && to != null) return ResponseEntity.ok(reportRepository.findByReportDateBetween(from, to));
        return ResponseEntity.ok(reportRepository.findAll());
    }

    @Operation(summary = "Add a dealer rating")
    @PostMapping("/ratings")
    public ResponseEntity<DealerRating> addRating(@RequestBody DealerRating rating) {
        DealerRating saved = ratingRepository.save(rating);
        logger.info("Rating added for dealer {}", saved.getDealerId());
        return ResponseEntity.ok(saved);
    }

    @Operation(summary = "Get all ratings")
    @GetMapping("/ratings")
    public ResponseEntity<List<DealerRating>> getAllRatings() {
        return ResponseEntity.ok(ratingRepository.findAll());
    }

    @Operation(summary = "Get ratings for a dealer")
    @GetMapping("/ratings/dealer/{dealerId}")
    public ResponseEntity<List<DealerRating>> getRatingsForDealer(@PathVariable Long dealerId) {
        return ResponseEntity.ok(ratingRepository.findByDealerId(dealerId));
    }

    @Operation(summary = "Admin health check")
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "Admin service running"));
    }
}
