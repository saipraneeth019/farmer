package com.cropdeal.farmer.controller;

import com.cropdeal.farmer.dto.FarmerRequestDTO;
import com.cropdeal.farmer.dto.FarmerResponseDTO;
import com.cropdeal.farmer.repository.CropListingRepository;
import com.cropdeal.farmer.repository.FarmerRepository;
import com.cropdeal.farmer.service.FarmerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/farmers")
@Tag(name = "Farmer Commands", description = "Create and update farmer profiles")
public class FarmerCommandController {

    private static final Logger logger = LoggerFactory.getLogger(FarmerCommandController.class);
    private final FarmerService farmerService;
    private final FarmerRepository farmerRepository;
    private final CropListingRepository cropListingRepository;

    public FarmerCommandController(FarmerService farmerService,
                                   FarmerRepository farmerRepository,
                                   CropListingRepository cropListingRepository) {
        this.farmerService = farmerService;
        this.farmerRepository = farmerRepository;
        this.cropListingRepository = cropListingRepository;
    }

    @Operation(summary = "Create farmer profile (register via /api/auth/register first)")
    @PostMapping
    public ResponseEntity<FarmerResponseDTO> createFarmer(@Valid @RequestBody FarmerRequestDTO dto) {
        FarmerResponseDTO saved = farmerService.createFarmer(dto);
        logger.info("Farmer profile created: {}", saved.getId());
        return ResponseEntity.status(201).body(saved);
    }

    @Operation(summary = "Update farmer profile")
    @PutMapping("/{id}")
    public ResponseEntity<FarmerResponseDTO> updateFarmer(@PathVariable Long id,
                                                           @Valid @RequestBody FarmerRequestDTO dto) {
        return ResponseEntity.ok(farmerService.updateFarmer(id, dto));
    }

    @Operation(summary = "Toggle farmer active/inactive")
    @PatchMapping("/{id}/status")
    public ResponseEntity<?> toggleStatus(@PathVariable Long id, @RequestParam boolean active) {
        return farmerRepository.findById(id).map(f -> {
            f.setActive(active);
            return ResponseEntity.ok(farmerRepository.save(f));
        }).orElseThrow(() -> new IllegalArgumentException("Farmer not found: " + id));
    }

    @Operation(summary = "Delete farmer")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFarmer(@PathVariable Long id) {
        farmerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Farmer not found: " + id));
        cropListingRepository.deleteByFarmerId(id);
        farmerRepository.deleteById(id);
        logger.info("Deleted farmer {}", id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Delete all farmers")
    @DeleteMapping
    public ResponseEntity<Void> deleteAllFarmers() {
        cropListingRepository.deleteAll();
        farmerRepository.deleteAll();
        return ResponseEntity.noContent().build();
    }
}
