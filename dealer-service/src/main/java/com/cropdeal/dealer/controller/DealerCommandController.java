package com.cropdeal.dealer.controller;

import com.cropdeal.dealer.client.AuthClient;
import com.cropdeal.dealer.model.Dealer;
import com.cropdeal.dealer.repository.DealerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/dealers")
@Tag(name = "Dealer Commands", description = "Create, update and delete dealers")
public class DealerCommandController {

    private static final Logger logger = LoggerFactory.getLogger(DealerCommandController.class);

    private final DealerRepository dealerRepository;
    private final AuthClient authClient;

    public DealerCommandController(DealerRepository dealerRepository, AuthClient authClient) {
        this.dealerRepository = dealerRepository;
        this.authClient = authClient;
    }

    @Operation(summary = "Create dealer profile (must register via /api/auth/register first)")
    @PostMapping
    public ResponseEntity<Dealer> createDealer(@RequestBody Dealer dealer) {
        if (dealerRepository.findByEmail(dealer.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Dealer profile already exists for: " + dealer.getEmail());
        }
        // Fetch email and password from auth-service
        Map<String, Object> authUser = authClient.getUserByEmail(dealer.getEmail());
        dealer.setEmail((String) authUser.get("email"));
        dealer.setPassword((String) authUser.get("password")); // already BCrypt encoded
        Dealer saved = dealerRepository.save(dealer);
        logger.info("Created dealer with id {}", saved.getId());
        return ResponseEntity.ok(saved);
    }

    @Operation(summary = "Update dealer profile")
    @PutMapping("/{id}")
    public ResponseEntity<Dealer> updateDealer(@PathVariable Long id, @RequestBody Dealer update) {
        Dealer existing = dealerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Dealer not found"));
        existing.setName(update.getName());
        existing.setPhone(update.getPhone());
        existing.setLocation(update.getLocation());
        existing.setAccountNumber(update.getAccountNumber());
        existing.setSubscribedCropType(update.getSubscribedCropType());
        existing.setActive(update.isActive());
        Dealer saved = dealerRepository.save(existing);
        logger.info("Updated dealer {}", id);
        return ResponseEntity.ok(saved);
    }

    @Operation(summary = "Subscribe dealer to a crop type")
    @PostMapping("/{id}/subscribe")
    public ResponseEntity<Dealer> subscribe(@PathVariable Long id, @RequestParam String cropType) {
        Dealer existing = dealerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Dealer not found"));
        existing.setSubscribedCropType(cropType);
        Dealer saved = dealerRepository.save(existing);
        logger.info("Dealer {} subscribed to crop type {}", id, cropType);
        return ResponseEntity.ok(saved);
    }

    @Operation(summary = "Toggle dealer active status")
    @PatchMapping("/{id}/status")
    public ResponseEntity<Dealer> toggleStatus(@PathVariable Long id, @RequestParam boolean active) {
        Dealer existing = dealerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Dealer not found"));
        existing.setActive(active);
        return ResponseEntity.ok(dealerRepository.save(existing));
    }

    @Operation(summary = "Delete a dealer")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDealer(@PathVariable Long id) {
        dealerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Dealer not found"));
        dealerRepository.deleteById(id);
        logger.info("Deleted dealer {}", id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    public ResponseEntity<Void> deleteAllDealers() {
        dealerRepository.deleteAll();
        logger.info("Deleted all dealers");
        return ResponseEntity.noContent().build();
    }
}
