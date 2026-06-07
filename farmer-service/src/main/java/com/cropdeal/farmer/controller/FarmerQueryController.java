package com.cropdeal.farmer.controller;

import com.cropdeal.farmer.model.Farmer;
import com.cropdeal.farmer.repository.FarmerRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/farmers")
@Tag(name = "Farmer Queries", description = "Search and get farmer details")
public class FarmerQueryController {

    private final FarmerRepository farmerRepository;

    public FarmerQueryController(FarmerRepository farmerRepository) {
        this.farmerRepository = farmerRepository;
    }

    @Operation(summary = "List all farmers or filter by crop type")
    @GetMapping
    public ResponseEntity<List<Farmer>> listFarmers(@RequestParam(required = false) String cropType) {
        if (cropType != null) {
            return ResponseEntity.ok(farmerRepository.findByCropTypeContainingIgnoreCase(cropType));
        }
        return ResponseEntity.ok(farmerRepository.findAll());
    }

    @Operation(summary = "Get farmer by ID")
    @GetMapping("/{id}")
    public ResponseEntity<Farmer> getFarmer(@PathVariable Long id) {
        Farmer farmer = farmerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Farmer not found"));
        return ResponseEntity.ok(farmer);
    }
}
