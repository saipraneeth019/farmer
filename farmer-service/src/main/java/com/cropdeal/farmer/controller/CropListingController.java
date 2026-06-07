package com.cropdeal.farmer.controller;

import com.cropdeal.farmer.model.CropListing;
import com.cropdeal.farmer.repository.CropListingRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/crops")
@Tag(name = "Crop Listings", description = "Publish and manage crop listings")
public class CropListingController {

    private static final Logger logger = LoggerFactory.getLogger(CropListingController.class);

    private final CropListingRepository cropListingRepository;

    public CropListingController(CropListingRepository cropListingRepository) {
        this.cropListingRepository = cropListingRepository;
    }

    @Operation(summary = "Publish a new crop listing")
    @PostMapping
    public ResponseEntity<CropListing> publishCrop(@RequestBody CropListing crop) {
        CropListing saved = cropListingRepository.save(crop);
        logger.info("Published crop listing {}", saved.getId());
        return ResponseEntity.ok(saved);
    }

    @Operation(summary = "List crops or filter by name/farmerId")
    @GetMapping
    public ResponseEntity<List<CropListing>> listCrops(
            @RequestParam(required = false) String cropName,
            @RequestParam(required = false) Long farmerId) {
        if (farmerId != null) {
            return ResponseEntity.ok(cropListingRepository.findByFarmerId(farmerId));
        }
        if (cropName != null) {
            return ResponseEntity.ok(cropListingRepository.findByCropNameContainingIgnoreCase(cropName));
        }
        return ResponseEntity.ok(cropListingRepository.findAll());
    }

    @Operation(summary = "Get crop by ID")
    @GetMapping("/{id}")
    public ResponseEntity<CropListing> getCrop(@PathVariable Long id) {
        CropListing crop = cropListingRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Crop not found"));
        return ResponseEntity.ok(crop);
    }

    @Operation(summary = "Update crop listing")
    @PutMapping("/{id}")
    public ResponseEntity<CropListing> updateCrop(@PathVariable Long id, @RequestBody CropListing update) {
        CropListing existing = cropListingRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Crop not found"));
        existing.setCropCategory(update.getCropCategory());
        existing.setCropName(update.getCropName());
        existing.setQuantity(update.getQuantity());
        existing.setUnit(update.getUnit());
        existing.setLocation(update.getLocation());
        existing.setStatus(update.getStatus());
        return ResponseEntity.ok(cropListingRepository.save(existing));
    }

    @Operation(summary = "Delete crop listing")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCrop(@PathVariable Long id) {
        cropListingRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Crop not found"));
        cropListingRepository.deleteById(id);
        logger.info("Deleted crop listing {}", id);
        return ResponseEntity.noContent().build();
    }
}
