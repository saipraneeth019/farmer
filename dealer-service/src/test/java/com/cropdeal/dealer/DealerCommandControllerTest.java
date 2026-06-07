package com.cropdeal.dealer;

import com.cropdeal.dealer.client.AuthClient;
import com.cropdeal.dealer.controller.DealerCommandController;
import com.cropdeal.dealer.model.Dealer;
import com.cropdeal.dealer.repository.DealerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DealerCommandControllerTest {

    @Mock DealerRepository dealerRepository;
    @Mock AuthClient authClient;
    @InjectMocks DealerCommandController controller;

    private Dealer makeDealer(Long id, String name, String email) {
        Dealer d = new Dealer();
        d.setId(id);
        d.setName(name);
        d.setEmail(email);
        d.setPhone("8888888888");
        d.setLocation("Chennai");
        d.setAccountNumber("9876543210");
        d.setSubscribedCropType("Tomato");
        d.setActive(true);
        return d;
    }

    @Test
    void createDealer_success() {
        Dealer dealer = makeDealer(1L, "Bob", "bob@test.com");
        when(dealerRepository.findByEmail("bob@test.com")).thenReturn(Optional.empty());
        when(authClient.getUserByEmail("bob@test.com")).thenReturn(Map.of("email", "bob@test.com", "password", "encoded"));
        when(dealerRepository.save(any())).thenReturn(dealer);
        ResponseEntity<Dealer> response = controller.createDealer(dealer);
        assertEquals(200, response.getStatusCode().value());
        assertEquals("Bob", response.getBody().getName());
    }

    @Test
    void createDealer_duplicate_throws() {
        Dealer dealer = makeDealer(1L, "Bob", "bob@test.com");
        when(dealerRepository.findByEmail("bob@test.com")).thenReturn(Optional.of(dealer));
        assertThrows(IllegalArgumentException.class, () -> controller.createDealer(dealer));
        verify(dealerRepository, never()).save(any());
    }

    @Test
    void updateDealer_success() {
        Dealer existing = makeDealer(1L, "Bob", "bob@test.com");
        Dealer update = makeDealer(null, "Bob Updated", "bob@test.com");
        when(dealerRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(dealerRepository.save(any())).thenReturn(existing);
        ResponseEntity<Dealer> response = controller.updateDealer(1L, update);
        assertEquals(200, response.getStatusCode().value());
        verify(dealerRepository).save(existing);
    }

    @Test
    void updateDealer_notFound_throws() {
        when(dealerRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> controller.updateDealer(99L, new Dealer()));
    }

    @Test
    void subscribe_updatesCropType() {
        Dealer dealer = makeDealer(1L, "Bob", "bob@test.com");
        when(dealerRepository.findById(1L)).thenReturn(Optional.of(dealer));
        when(dealerRepository.save(any())).thenReturn(dealer);
        ResponseEntity<Dealer> response = controller.subscribe(1L, "Wheat");
        assertEquals(200, response.getStatusCode().value());
        assertEquals("Wheat", dealer.getSubscribedCropType());
    }

    @Test
    void subscribe_notFound_throws() {
        when(dealerRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> controller.subscribe(99L, "Tomato"));
    }

    @Test
    void deleteDealer_success() {
        when(dealerRepository.findById(1L)).thenReturn(Optional.of(makeDealer(1L, "Bob", "bob@test.com")));
        ResponseEntity<Void> response = controller.deleteDealer(1L);
        assertEquals(204, response.getStatusCode().value());
        verify(dealerRepository).deleteById(1L);
    }

    @Test
    void deleteDealer_notFound_throws() {
        when(dealerRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> controller.deleteDealer(99L));
    }

    @Test
    void toggleStatus_success() {
        Dealer dealer = makeDealer(1L, "Bob", "bob@test.com");
        when(dealerRepository.findById(1L)).thenReturn(Optional.of(dealer));
        when(dealerRepository.save(any())).thenReturn(dealer);
        ResponseEntity<Dealer> response = controller.toggleStatus(1L, false);
        assertEquals(200, response.getStatusCode().value());
        assertFalse(dealer.isActive());
    }

    @Test
    void toggleStatus_notFound_throws() {
        when(dealerRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> controller.toggleStatus(99L, true));
    }

    @Test
    void deleteAllDealers_success() {
        ResponseEntity<Void> response = controller.deleteAllDealers();
        assertEquals(204, response.getStatusCode().value());
        verify(dealerRepository).deleteAll();
    }

    @Test
    void dealer_gettersSetters() {
        Dealer d = makeDealer(1L, "Bob", "bob@test.com");
        assertEquals(1L, d.getId());
        assertEquals("Bob", d.getName());
        assertEquals("bob@test.com", d.getEmail());
        assertEquals("8888888888", d.getPhone());
        assertEquals("Chennai", d.getLocation());
        assertEquals("9876543210", d.getAccountNumber());
        assertEquals("Tomato", d.getSubscribedCropType());
        assertTrue(d.isActive());
        d.setPassword("encoded");
        assertEquals("encoded", d.getPassword());
    }
}
