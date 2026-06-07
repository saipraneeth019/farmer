package com.cropdeal.dealer;

import com.cropdeal.dealer.client.AuthClient;
import com.cropdeal.dealer.controller.DealerCommandController;
import com.cropdeal.dealer.model.Dealer;
import com.cropdeal.dealer.repository.DealerRepository;
import org.junit.jupiter.api.BeforeEach;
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
class DealerServiceTest {

    @Mock private DealerRepository repository;
    @Mock private AuthClient authClient;
    @InjectMocks private DealerCommandController controller;

    private Dealer dealer;

    @BeforeEach
    void setUp() {
        dealer = new Dealer();
        dealer.setId(1L);
        dealer.setName("Suresh Traders");
        dealer.setEmail("suresh@test.com");
        dealer.setPassword("encoded");
        dealer.setPhone("9123456789");
        dealer.setLocation("Chennai");
        dealer.setSubscribedCropType("Tomato");
        dealer.setAccountNumber("ACC002");
        dealer.setActive(true);
    }

    @Test
    void createDealer_success() {
        when(repository.findByEmail("suresh@test.com")).thenReturn(Optional.empty());
        when(authClient.getUserByEmail("suresh@test.com")).thenReturn(Map.of("email", "suresh@test.com", "password", "encoded"));
        when(repository.save(any(Dealer.class))).thenReturn(dealer);

        ResponseEntity<Dealer> response = controller.createDealer(dealer);

        assertEquals(200, response.getStatusCode().value());
        assertEquals("Suresh Traders", response.getBody().getName());
        verify(repository).save(any(Dealer.class));
    }

    @Test
    void createDealer_duplicate_throws() {
        when(repository.findByEmail("suresh@test.com")).thenReturn(Optional.of(dealer));
        assertThrows(IllegalArgumentException.class, () -> controller.createDealer(dealer));
    }

    @Test
    void subscribe_success() {
        when(repository.findById(1L)).thenReturn(Optional.of(dealer));
        when(repository.save(any(Dealer.class))).thenReturn(dealer);

        ResponseEntity<Dealer> response = controller.subscribe(1L, "Potato");

        assertEquals(200, response.getStatusCode().value());
        assertEquals("Potato", dealer.getSubscribedCropType());
    }

    @Test
    void subscribe_notFound_throws() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> controller.subscribe(99L, "Tomato"));
    }

    @Test
    void updateDealer_success() {
        when(repository.findById(1L)).thenReturn(Optional.of(dealer));
        when(repository.save(any(Dealer.class))).thenReturn(dealer);

        Dealer update = new Dealer();
        update.setName("Updated Name");
        update.setPhone("9999999999");
        update.setLocation("Mumbai");
        update.setSubscribedCropType("Rice");
        update.setAccountNumber("ACC003");
        update.setActive(true);

        ResponseEntity<Dealer> response = controller.updateDealer(1L, update);
        assertEquals(200, response.getStatusCode().value());
        assertEquals("Updated Name", dealer.getName());
    }

    @Test
    void updateDealer_notFound_throws() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> controller.updateDealer(99L, new Dealer()));
    }

    @Test
    void toggleStatus_success() {
        when(repository.findById(1L)).thenReturn(Optional.of(dealer));
        when(repository.save(any(Dealer.class))).thenReturn(dealer);

        ResponseEntity<Dealer> response = controller.toggleStatus(1L, false);

        assertEquals(200, response.getStatusCode().value());
        assertFalse(dealer.isActive());
    }

    @Test
    void toggleStatus_notFound_throws() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> controller.toggleStatus(99L, true));
    }

    @Test
    void deleteDealer_success() {
        when(repository.findById(1L)).thenReturn(Optional.of(dealer));

        ResponseEntity<Void> response = controller.deleteDealer(1L);

        assertEquals(204, response.getStatusCode().value());
        verify(repository).deleteById(1L);
    }

    @Test
    void deleteDealer_notFound_throws() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> controller.deleteDealer(99L));
    }

    @Test
    void deleteAllDealers_success() {
        ResponseEntity<Void> response = controller.deleteAllDealers();
        assertEquals(204, response.getStatusCode().value());
        verify(repository).deleteAll();
    }
}
