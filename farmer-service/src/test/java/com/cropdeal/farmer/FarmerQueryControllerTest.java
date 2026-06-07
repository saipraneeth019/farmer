package com.cropdeal.farmer;

import com.cropdeal.farmer.controller.FarmerQueryController;
import com.cropdeal.farmer.model.Farmer;
import com.cropdeal.farmer.repository.FarmerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FarmerQueryControllerTest {

    @Mock FarmerRepository farmerRepository;
    @InjectMocks FarmerQueryController queryController;

    private Farmer makeFarmer(Long id, String name) {
        Farmer f = new Farmer();
        f.setId(id);
        f.setName(name);
        f.setEmail("test@test.com");
        f.setCropType("Tomato");
        return f;
    }

    @Test
    void listFarmers_all() {
        when(farmerRepository.findAll()).thenReturn(List.of(makeFarmer(1L, "Alice")));
        ResponseEntity<List<Farmer>> response = queryController.listFarmers(null);
        assertEquals(200, response.getStatusCode().value());
        assertEquals(1, response.getBody().size());
    }

    @Test
    void listFarmers_byCropType() {
        when(farmerRepository.findByCropTypeContainingIgnoreCase("Tomato"))
                .thenReturn(List.of(makeFarmer(1L, "Alice")));
        ResponseEntity<List<Farmer>> response = queryController.listFarmers("Tomato");
        assertEquals(1, response.getBody().size());
    }

    @Test
    void getFarmer_found() {
        when(farmerRepository.findById(1L)).thenReturn(Optional.of(makeFarmer(1L, "Alice")));
        ResponseEntity<Farmer> response = queryController.getFarmer(1L);
        assertEquals(200, response.getStatusCode().value());
        assertEquals("Alice", response.getBody().getName());
    }

    @Test
    void getFarmer_notFound_throws() {
        when(farmerRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> queryController.getFarmer(99L));
    }
}
