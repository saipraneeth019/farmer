package com.cropdeal.dealer;

import com.cropdeal.dealer.controller.DealerQueryController;
import com.cropdeal.dealer.model.Dealer;
import com.cropdeal.dealer.repository.DealerRepository;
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
class DealerQueryControllerTest {

    @Mock DealerRepository dealerRepository;
    @InjectMocks DealerQueryController queryController;

    private Dealer makeDealer(Long id, String name) {
        Dealer d = new Dealer();
        d.setId(id);
        d.setName(name);
        d.setEmail("test@test.com");
        d.setSubscribedCropType("Tomato");
        return d;
    }

    @Test
    void listDealers_all() {
        when(dealerRepository.findAll()).thenReturn(List.of(makeDealer(1L, "Bob")));
        ResponseEntity<List<Dealer>> response = queryController.listDealers();
        assertEquals(200, response.getStatusCode().value());
        assertEquals(1, response.getBody().size());
    }

    @Test
    void getDealer_found() {
        when(dealerRepository.findById(1L)).thenReturn(Optional.of(makeDealer(1L, "Bob")));
        ResponseEntity<Dealer> response = queryController.getDealer(1L);
        assertEquals(200, response.getStatusCode().value());
        assertEquals("Bob", response.getBody().getName());
    }

    @Test
    void getDealer_notFound_throws() {
        when(dealerRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> queryController.getDealer(99L));
    }

    @Test
    void searchByCrop_success() {
        when(dealerRepository.findBySubscribedCropTypeContainingIgnoreCase("Tomato"))
                .thenReturn(List.of(makeDealer(1L, "Bob")));
        ResponseEntity<List<Dealer>> response = queryController.searchByCrop("Tomato");
        assertEquals(1, response.getBody().size());
    }
}
