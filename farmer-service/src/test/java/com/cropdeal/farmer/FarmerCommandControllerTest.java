package com.cropdeal.farmer;

import com.cropdeal.farmer.controller.FarmerCommandController;
import com.cropdeal.farmer.dto.FarmerRequestDTO;
import com.cropdeal.farmer.dto.FarmerResponseDTO;
import com.cropdeal.farmer.model.Farmer;
import com.cropdeal.farmer.repository.CropListingRepository;
import com.cropdeal.farmer.repository.FarmerRepository;
import com.cropdeal.farmer.service.FarmerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FarmerCommandControllerTest {

    @Mock FarmerService farmerService;
    @Mock FarmerRepository farmerRepository;
    @Mock CropListingRepository cropListingRepository;
    @InjectMocks FarmerCommandController controller;

    private FarmerRequestDTO requestDTO;
    private FarmerResponseDTO responseDTO;
    private Farmer farmer;

    @BeforeEach
    void setUp() {
        requestDTO = new FarmerRequestDTO();
        requestDTO.setName("Alice");
        requestDTO.setEmail("alice@test.com");
        requestDTO.setPhone("9999999999");
        requestDTO.setLocation("Hyderabad");
        requestDTO.setCropType("Tomato");
        requestDTO.setAccountNumber("1234567890");

        responseDTO = new FarmerResponseDTO(1L, "Alice", "alice@test.com",
                "9999999999", "Hyderabad", "Tomato", "1234567890", true);

        farmer = new Farmer();
        farmer.setId(1L);
        farmer.setName("Alice");
        farmer.setEmail("alice@test.com");
        farmer.setPhone("9999999999");
        farmer.setLocation("Hyderabad");
        farmer.setAccountNumber("1234567890");
        farmer.setActive(true);
    }

    @Test
    void createFarmer_returnsSavedFarmer() {
        when(farmerService.createFarmer(any(FarmerRequestDTO.class))).thenReturn(responseDTO);

        ResponseEntity<FarmerResponseDTO> response = controller.createFarmer(requestDTO);

        assertEquals(201, response.getStatusCode().value());
        assertEquals("Alice", response.getBody().getName());
        verify(farmerService).createFarmer(any(FarmerRequestDTO.class));
    }

    @Test
    void updateFarmer_updatesAndReturns() {
        when(farmerService.updateFarmer(eq(1L), any(FarmerRequestDTO.class))).thenReturn(responseDTO);

        ResponseEntity<FarmerResponseDTO> response = controller.updateFarmer(1L, requestDTO);

        assertEquals(200, response.getStatusCode().value());
        assertEquals("Alice", response.getBody().getName());
        verify(farmerService).updateFarmer(eq(1L), any(FarmerRequestDTO.class));
    }

    @Test
    void updateFarmer_notFound_throws() {
        when(farmerService.updateFarmer(eq(99L), any(FarmerRequestDTO.class)))
                .thenThrow(new IllegalArgumentException("Farmer not found: 99"));

        assertThrows(IllegalArgumentException.class, () -> controller.updateFarmer(99L, requestDTO));
    }

    @Test
    void deleteFarmer_success() {
        when(farmerRepository.findById(1L)).thenReturn(Optional.of(farmer));

        ResponseEntity<Void> response = controller.deleteFarmer(1L);

        assertEquals(204, response.getStatusCode().value());
        verify(farmerRepository).deleteById(1L);
        verify(cropListingRepository).deleteByFarmerId(1L);
    }

    @Test
    void deleteFarmer_notFound_throws() {
        when(farmerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> controller.deleteFarmer(99L));
    }

    @Test
    void toggleStatus_success() {
        when(farmerRepository.findById(1L)).thenReturn(Optional.of(farmer));
        when(farmerRepository.save(any(Farmer.class))).thenReturn(farmer);

        ResponseEntity<?> response = controller.toggleStatus(1L, false);

        assertEquals(200, response.getStatusCode().value());
        assertFalse(farmer.isActive());
    }

    @Test
    void toggleStatus_notFound_throws() {
        when(farmerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> controller.toggleStatus(99L, true));
    }

    @Test
    void deleteAllFarmers_success() {
        ResponseEntity<Void> response = controller.deleteAllFarmers();
        assertEquals(204, response.getStatusCode().value());
        verify(farmerRepository).deleteAll();
        verify(cropListingRepository).deleteAll();
    }
}
