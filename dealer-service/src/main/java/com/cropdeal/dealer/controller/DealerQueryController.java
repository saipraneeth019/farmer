package com.cropdeal.dealer.controller;

import com.cropdeal.dealer.model.Dealer;
import com.cropdeal.dealer.repository.DealerRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dealers")
@Tag(name = "Dealer Queries", description = "Search and get dealer details")
public class DealerQueryController {

    private final DealerRepository dealerRepository;

    public DealerQueryController(DealerRepository dealerRepository) {
        this.dealerRepository = dealerRepository;
    }

    @Operation(summary = "List all dealers")
    @GetMapping
    public ResponseEntity<List<Dealer>> listDealers() {
        return ResponseEntity.ok(dealerRepository.findAll());
    }

    @Operation(summary = "Get dealer by ID")
    @GetMapping("/{id}")
    public ResponseEntity<Dealer> getDealer(@PathVariable Long id) {
        Dealer dealer = dealerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Dealer not found"));
        return ResponseEntity.ok(dealer);
    }

    @Operation(summary = "Search dealers by subscribed crop type")
    @GetMapping("/search")
    public ResponseEntity<List<Dealer>> searchByCrop(@RequestParam String cropType) {
        return ResponseEntity.ok(dealerRepository.findBySubscribedCropTypeContainingIgnoreCase(cropType));
    }
}
