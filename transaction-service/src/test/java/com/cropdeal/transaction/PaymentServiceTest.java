package com.cropdeal.transaction;

import com.cropdeal.transaction.client.DealerClient;
import com.cropdeal.transaction.client.FarmerClient;
import com.cropdeal.transaction.controller.PaymentController;
import com.cropdeal.transaction.model.Invoice;
import com.cropdeal.transaction.model.PaymentEvent;
import com.cropdeal.transaction.model.Receipt;
import com.cropdeal.transaction.repository.InvoiceRepository;
import com.cropdeal.transaction.repository.PaymentEventRepository;
import com.cropdeal.transaction.repository.ReceiptRepository;
import com.cropdeal.transaction.service.PaymentService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock PaymentEventRepository paymentEventRepository;
    @Mock ReceiptRepository receiptRepository;
    @Mock InvoiceRepository invoiceRepository;
    @Mock FarmerClient farmerClient;
    @Mock DealerClient dealerClient;
    @InjectMocks PaymentService paymentService;

    @Mock PaymentService paymentServiceMock;
    @InjectMocks PaymentController paymentController;

    private PaymentEvent makeEvent() {
        PaymentEvent event = new PaymentEvent();
        event.setId(1L);
        event.setFarmerId(1L);
        event.setDealerId(2L);
        event.setFarmerName("Alice");
        event.setDealerName("Bob");
        event.setCropType("Tomato");
        event.setAmount(BigDecimal.valueOf(500));
        event.setQuantity(10.0);
        event.setStatus("COMPLETED");
        return event;
    }

    // PaymentService tests
    @Test
    void publishPayment_savesEventAndGeneratesReceiptAndInvoice() {
        PaymentEvent event = makeEvent();
        when(farmerClient.getFarmer(1L)).thenReturn(Map.of("name", "Alice"));
        when(dealerClient.getDealer(2L)).thenReturn(Map.of("name", "Bob"));
        when(paymentEventRepository.save(any())).thenReturn(event);
        PaymentEvent result = paymentService.publishPayment(event);
        assertEquals(1L, result.getId());
        verify(receiptRepository).save(any());
        verify(invoiceRepository).save(any());
    }

    @Test
    void publishPayment_feignFails_continuesGracefully() {
        PaymentEvent event = makeEvent();
        when(farmerClient.getFarmer(1L)).thenThrow(new RuntimeException("Feign error"));
        when(dealerClient.getDealer(2L)).thenThrow(new RuntimeException("Feign error"));
        when(paymentEventRepository.save(any())).thenReturn(event);
        PaymentEvent result = paymentService.publishPayment(event);
        assertNotNull(result);
        verify(receiptRepository).save(any());
        verify(invoiceRepository).save(any());
    }

    @Test
    void getPayment_found() {
        when(paymentEventRepository.findById(1L)).thenReturn(Optional.of(makeEvent()));
        PaymentEvent result = paymentService.getPayment(1L);
        assertEquals(1L, result.getId());
    }

    @Test
    void getPayment_notFound_throws() {
        when(paymentEventRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> paymentService.getPayment(99L));
    }

    @Test
    void getAllPayments_returnsList() {
        when(paymentEventRepository.findAll()).thenReturn(List.of(makeEvent()));
        assertEquals(1, paymentService.getAllPayments().size());
    }

    @Test
    void getAllPayments_returnsEmpty() {
        when(paymentEventRepository.findAll()).thenReturn(List.of());
        assertEquals(0, paymentService.getAllPayments().size());
    }

    @Test
    void getReceiptsByFarmer_returnsList() {
        when(receiptRepository.findByFarmerId(1L)).thenReturn(List.of(new Receipt()));
        assertEquals(1, paymentService.getReceiptsByFarmer(1L).size());
    }

    @Test
    void getInvoicesByDealer_returnsList() {
        when(invoiceRepository.findByDealerId(2L)).thenReturn(List.of(new Invoice()));
        assertEquals(1, paymentService.getInvoicesByDealer(2L).size());
    }

    @Test
    void publishPaymentAsync_returnsCompletableFuture() throws Exception {
        PaymentEvent event = makeEvent();
        when(farmerClient.getFarmer(1L)).thenReturn(Map.of("name", "Alice"));
        when(dealerClient.getDealer(2L)).thenReturn(Map.of("name", "Bob"));
        when(paymentEventRepository.save(any())).thenReturn(event);
        PaymentEvent result = paymentService.publishPaymentAsync(event).get();
        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    void publishPayment_withRabbitTemplate_publishesEvent() {
        PaymentEvent event = makeEvent();
        when(farmerClient.getFarmer(1L)).thenReturn(Map.of("name", "Alice"));
        when(dealerClient.getDealer(2L)).thenReturn(Map.of("name", "Bob"));
        when(paymentEventRepository.save(any())).thenReturn(event);
        org.springframework.amqp.rabbit.core.RabbitTemplate mockRabbit =
                mock(org.springframework.amqp.rabbit.core.RabbitTemplate.class);
        org.springframework.test.util.ReflectionTestUtils.setField(paymentService, "rabbitTemplate", mockRabbit);
        PaymentEvent result = paymentService.publishPayment(event);
        assertNotNull(result);
        verify(mockRabbit).convertAndSend(eq("cropdeal.payment.events"), eq(event));
        org.springframework.test.util.ReflectionTestUtils.setField(paymentService, "rabbitTemplate", null);
    }

    // PaymentController tests
    @Test
    void controller_createPayment_success() {
        PaymentEvent event = makeEvent();
        when(paymentServiceMock.publishPayment(any())).thenReturn(event);
        Map<String, Object> request = new HashMap<>();
        request.put("farmerId", 1);
        request.put("dealerId", 2);
        request.put("cropType", "Tomato");
        request.put("quantity", 10.0);
        request.put("amount", 500.0);
        ResponseEntity<PaymentEvent> response = paymentController.createPayment(request);
        assertEquals(200, response.getStatusCode().value());
    }

    @Test
    void controller_createPayment_withNames() {
        PaymentEvent event = makeEvent();
        when(paymentServiceMock.publishPayment(any())).thenReturn(event);
        Map<String, Object> request = new HashMap<>();
        request.put("farmerId", 1);
        request.put("dealerId", 2);
        request.put("farmerName", "Alice");
        request.put("dealerName", "Bob");
        request.put("cropType", "Tomato");
        request.put("quantity", 10.0);
        request.put("amount", 500.0);
        ResponseEntity<PaymentEvent> response = paymentController.createPayment(request);
        assertEquals(200, response.getStatusCode().value());
    }

    @Test
    void controller_listPayments_success() {
        when(paymentServiceMock.getAllPayments()).thenReturn(List.of(makeEvent()));
        ResponseEntity<List<PaymentEvent>> response = paymentController.listPayments();
        assertEquals(200, response.getStatusCode().value());
        assertEquals(1, response.getBody().size());
    }

    @Test
    void controller_getPayment_success() {
        when(paymentServiceMock.getPayment(1L)).thenReturn(makeEvent());
        ResponseEntity<PaymentEvent> response = paymentController.getPayment(1L);
        assertEquals(200, response.getStatusCode().value());
    }

    @Test
    void controller_getReceiptsForFarmer_success() {
        when(paymentServiceMock.getReceiptsByFarmer(1L)).thenReturn(List.of(new Receipt()));
        ResponseEntity<List<Receipt>> response = paymentController.getReceiptsForFarmer(1L);
        assertEquals(200, response.getStatusCode().value());
        assertEquals(1, response.getBody().size());
    }

    @Test
    void controller_getInvoicesForDealer_success() {
        when(paymentServiceMock.getInvoicesByDealer(1L)).thenReturn(List.of(new Invoice()));
        ResponseEntity<List<Invoice>> response = paymentController.getInvoicesForDealer(1L);
        assertEquals(200, response.getStatusCode().value());
        assertEquals(1, response.getBody().size());
    }

    // Model tests - PaymentEvent
    @Test
    void paymentEvent_gettersSetters() {
        PaymentEvent e = makeEvent();
        assertEquals(1L, e.getId());
        assertEquals(1L, e.getFarmerId());
        assertEquals(2L, e.getDealerId());
        assertEquals("Alice", e.getFarmerName());
        assertEquals("Bob", e.getDealerName());
        assertEquals("Tomato", e.getCropType());
        assertEquals(BigDecimal.valueOf(500), e.getAmount());
        assertEquals(10.0, e.getQuantity());
        assertEquals("COMPLETED", e.getStatus());
        assertNotNull(e.getEventTime());
        Instant now = Instant.now();
        e.setEventTime(now);
        assertEquals(now, e.getEventTime());
    }

    // Model tests - Receipt
    @Test
    void receipt_gettersSetters() {
        Receipt r = new Receipt();
        r.setId(1L);
        r.setFarmerId(1L);
        r.setFarmerName("Alice");
        r.setDealerId(2L);
        r.setDealerName("Bob");
        r.setCropType("Tomato");
        r.setQuantity(10.0);
        r.setAmount(BigDecimal.valueOf(500));
        r.setPaymentEventId(1L);
        Instant now = Instant.now();
        r.setGeneratedAt(now);
        assertEquals(1L, r.getId());
        assertEquals(1L, r.getFarmerId());
        assertEquals("Alice", r.getFarmerName());
        assertEquals(2L, r.getDealerId());
        assertEquals("Bob", r.getDealerName());
        assertEquals("Tomato", r.getCropType());
        assertEquals(10.0, r.getQuantity());
        assertEquals(BigDecimal.valueOf(500), r.getAmount());
        assertEquals(1L, r.getPaymentEventId());
        assertEquals(now, r.getGeneratedAt());
    }

    // Model tests - Invoice
    @Test
    void invoice_gettersSetters() {
        Invoice i = new Invoice();
        i.setId(1L);
        i.setFarmerId(1L);
        i.setFarmerName("Alice");
        i.setDealerId(2L);
        i.setDealerName("Bob");
        i.setCropType("Tomato");
        i.setQuantity(10.0);
        i.setTotalAmount(BigDecimal.valueOf(500));
        i.setPaymentEventId(1L);
        Instant now = Instant.now();
        i.setGeneratedAt(now);
        assertEquals(1L, i.getId());
        assertEquals(1L, i.getFarmerId());
        assertEquals("Alice", i.getFarmerName());
        assertEquals(2L, i.getDealerId());
        assertEquals("Bob", i.getDealerName());
        assertEquals("Tomato", i.getCropType());
        assertEquals(10.0, i.getQuantity());
        assertEquals(BigDecimal.valueOf(500), i.getTotalAmount());
        assertEquals(1L, i.getPaymentEventId());
        assertEquals(now, i.getGeneratedAt());
    }
}
