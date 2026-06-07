package com.cropdeal.farmer;

import com.cropdeal.farmer.controller.CropListingController;
import com.cropdeal.farmer.model.CropListing;
import com.cropdeal.farmer.repository.CropListingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CropListingControllerTest {

    @Mock CropListingRepository cropListingRepository;
    @InjectMocks CropListingController cropController;

    private CropListing makeCrop(Long id, String name, Long farmerId) {
        CropListing c = new CropListing();
        c.setId(id);
        c.setCropName(name);
        c.setCropCategory("Vegetable");
        c.setQuantity(100.0);
        c.setUnit("kg");
        c.setLocation("Hyderabad");
        c.setFarmerId(farmerId);
        c.setStatus("AVAILABLE");
        return c;
    }

    @Test
    void publishCrop_success() {
        CropListing crop = makeCrop(1L, "Tomato", 1L);
        when(cropListingRepository.save(any())).thenReturn(crop);
        ResponseEntity<CropListing> response = cropController.publishCrop(crop);
        assertEquals(200, response.getStatusCode().value());
        assertEquals("Tomato", response.getBody().getCropName());
    }

    @Test
    void listCrops_all() {
        when(cropListingRepository.findAll()).thenReturn(List.of(makeCrop(1L, "Tomato", 1L)));
        ResponseEntity<List<CropListing>> response = cropController.listCrops(null, null);
        assertEquals(1, response.getBody().size());
    }

    @Test
    void listCrops_byFarmerId() {
        when(cropListingRepository.findByFarmerId(1L)).thenReturn(List.of(makeCrop(1L, "Tomato", 1L)));
        ResponseEntity<List<CropListing>> response = cropController.listCrops(null, 1L);
        assertEquals(1, response.getBody().size());
    }

    @Test
    void listCrops_byCropName() {
        when(cropListingRepository.findByCropNameContainingIgnoreCase("Tomato"))
                .thenReturn(List.of(makeCrop(1L, "Tomato", 1L)));
        ResponseEntity<List<CropListing>> response = cropController.listCrops("Tomato", null);
        assertEquals(1, response.getBody().size());
    }

    @Test
    void getCrop_found() {
        when(cropListingRepository.findById(1L)).thenReturn(Optional.of(makeCrop(1L, "Tomato", 1L)));
        ResponseEntity<CropListing> response = cropController.getCrop(1L);
        assertEquals(200, response.getStatusCode().value());
    }

    @Test
    void getCrop_notFound_throws() {
        when(cropListingRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> cropController.getCrop(99L));
    }

    @Test
    void updateCrop_success() {
        CropListing existing = makeCrop(1L, "Tomato", 1L);
        CropListing update = makeCrop(null, "Tomato Updated", 1L);
        when(cropListingRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(cropListingRepository.save(any())).thenReturn(existing);
        ResponseEntity<CropListing> response = cropController.updateCrop(1L, update);
        assertEquals(200, response.getStatusCode().value());
    }

    @Test
    void updateCrop_notFound_throws() {
        when(cropListingRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> cropController.updateCrop(99L, new CropListing()));
    }

    @Test
    void deleteCrop_success() {
        when(cropListingRepository.findById(1L)).thenReturn(Optional.of(makeCrop(1L, "Tomato", 1L)));
        ResponseEntity<Void> response = cropController.deleteCrop(1L);
        assertEquals(204, response.getStatusCode().value());
        verify(cropListingRepository).deleteById(1L);
    }

    @Test
    void deleteCrop_notFound_throws() {
        when(cropListingRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> cropController.deleteCrop(99L));
    }

    @Test
    void cropListing_gettersSetters() {
        CropListing c = makeCrop(1L, "Tomato", 1L);
        assertEquals(1L, c.getId());
        assertEquals("Tomato", c.getCropName());
        assertEquals("Vegetable", c.getCropCategory());
        assertEquals(100.0, c.getQuantity());
        assertEquals("kg", c.getUnit());
        assertEquals("Hyderabad", c.getLocation());
        assertEquals(1L, c.getFarmerId());
        assertEquals("AVAILABLE", c.getStatus());
    }
}
