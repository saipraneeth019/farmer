package com.cropdeal.farmer;

import com.cropdeal.farmer.client.AuthClient;
import com.cropdeal.farmer.dto.FarmerRequestDTO;
import com.cropdeal.farmer.dto.FarmerResponseDTO;
import com.cropdeal.farmer.model.Farmer;
import com.cropdeal.farmer.repository.FarmerRepository;
import com.cropdeal.farmer.service.FarmerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FarmerServiceTest {

    @Mock private FarmerRepository repository;
    @Mock private AuthClient authClient;
    @InjectMocks private FarmerService farmerService;

    private Farmer farmer;
    private FarmerRequestDTO requestDTO;

    @BeforeEach
    void setUp() {
        farmer = new Farmer();
        farmer.setId(1L);
        farmer.setName("Ravi Kumar");
        farmer.setEmail("ravi@test.com");
        farmer.setPassword("encoded");
        farmer.setPhone("9876543210");
        farmer.setLocation("Bangalore");
        farmer.setAccountNumber("ACC001");
        farmer.setActive(true);

        requestDTO = new FarmerRequestDTO();
        requestDTO.setName("Ravi Kumar");
        requestDTO.setEmail("ravi@test.com");
        requestDTO.setPhone("9876543210");
        requestDTO.setLocation("Bangalore");
        requestDTO.setAccountNumber("ACC001");
    }

    @Test
    void createFarmer_success() {
        when(repository.findByEmail("ravi@test.com")).thenReturn(Optional.empty());
        when(authClient.getUserByEmail("ravi@test.com")).thenReturn(Map.of("email", "ravi@test.com", "password", "encoded"));
        when(repository.save(any(Farmer.class))).thenReturn(farmer);

        FarmerResponseDTO result = farmerService.createFarmer(requestDTO);

        assertNotNull(result);
        assertEquals("Ravi Kumar", result.getName());
        assertEquals("ravi@test.com", result.getEmail());
        verify(repository).save(any(Farmer.class));
    }

    @Test
    void createFarmer_duplicateEmail_throws() {
        when(repository.findByEmail("ravi@test.com")).thenReturn(Optional.of(farmer));
        assertThrows(IllegalArgumentException.class, () -> farmerService.createFarmer(requestDTO));
        verify(repository, never()).save(any());
    }

    @Test
    void getAllFarmers_returnsList() {
        when(repository.findAll()).thenReturn(List.of(farmer));
        List<FarmerResponseDTO> result = farmerService.getAllFarmers();
        assertEquals(1, result.size());
        assertEquals("Ravi Kumar", result.get(0).getName());
    }

    @Test
    void getFarmerById_found() {
        when(repository.findById(1L)).thenReturn(Optional.of(farmer));
        FarmerResponseDTO result = farmerService.getFarmerById(1L);
        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    void getFarmerById_notFound_throws() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> farmerService.getFarmerById(99L));
    }

    @Test
    void updateFarmer_success() {
        when(repository.findById(1L)).thenReturn(Optional.of(farmer));
        when(repository.save(any(Farmer.class))).thenReturn(farmer);
        FarmerResponseDTO result = farmerService.updateFarmer(1L, requestDTO);
        assertNotNull(result);
        verify(repository).save(farmer);
    }

    @Test
    void updateFarmer_notFound_throws() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> farmerService.updateFarmer(99L, requestDTO));
    }

    @Test
    void farmer_gettersSetters() {
        Farmer f = new Farmer();
        f.setId(1L);
        f.setName("Ravi");
        f.setEmail("ravi@test.com");
        f.setPhone("9876543210");
        f.setLocation("Bangalore");
        f.setCropType("Tomato");
        f.setPassword("encoded");
        f.setAccountNumber("ACC001");
        f.setActive(true);
        assertEquals(1L, f.getId());
        assertEquals("Ravi", f.getName());
        assertEquals("ravi@test.com", f.getEmail());
        assertEquals("9876543210", f.getPhone());
        assertEquals("Bangalore", f.getLocation());
        assertEquals("Tomato", f.getCropType());
        assertEquals("encoded", f.getPassword());
        assertEquals("ACC001", f.getAccountNumber());
        assertTrue(f.isActive());
    }
}
