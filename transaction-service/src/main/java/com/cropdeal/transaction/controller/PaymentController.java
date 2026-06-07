package com.cropdeal.transaction.controller;

import com.cropdeal.transaction.model.Invoice;
import com.cropdeal.transaction.model.PaymentEvent;
import com.cropdeal.transaction.model.Receipt;
import com.cropdeal.transaction.service.PaymentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
@Tag(name = "Payments", description = "Payments, receipts and invoices")
public class PaymentController {

    private static final Logger logger = LoggerFactory.getLogger(PaymentController.class);

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @Operation(summary = "Create a payment (generates receipt and invoice)")
    @PostMapping
    public ResponseEntity<PaymentEvent> createPayment(@RequestBody Map<String, Object> request) {
        PaymentEvent event = new PaymentEvent();
        event.setFarmerId(Long.valueOf(request.get("farmerId").toString()));
        event.setDealerId(Long.valueOf(request.get("dealerId").toString()));
        event.setFarmerName(request.getOrDefault("farmerName", "").toString());
        event.setDealerName(request.getOrDefault("dealerName", "").toString());
        event.setCropType(request.get("cropType").toString());
        event.setQuantity(Double.parseDouble(request.get("quantity").toString()));
        event.setAmount(new BigDecimal(request.get("amount").toString()));
        event.setStatus("COMPLETED");

        PaymentEvent saved = paymentService.publishPayment(event);
        logger.info("Payment created for farmer {} by dealer {}", event.getFarmerId(), event.getDealerId());
        return ResponseEntity.ok(saved);
    }

    @Operation(summary = "List all payments")
    @GetMapping
    public ResponseEntity<List<PaymentEvent>> listPayments() {
        return ResponseEntity.ok(paymentService.getAllPayments());
    }

    @Operation(summary = "Get payment by ID")
    @GetMapping("/{id}")
    public ResponseEntity<PaymentEvent> getPayment(@PathVariable Long id) {
        return ResponseEntity.ok(paymentService.getPayment(id));
    }

    @Operation(summary = "Get receipts for a farmer")
    @GetMapping("/receipts/farmer/{farmerId}")
    public ResponseEntity<List<Receipt>> getReceiptsForFarmer(@PathVariable Long farmerId) {
        return ResponseEntity.ok(paymentService.getReceiptsByFarmer(farmerId));
    }

    @Operation(summary = "Get invoices for a dealer")
    @GetMapping("/invoices/dealer/{dealerId}")
    public ResponseEntity<List<Invoice>> getInvoicesForDealer(@PathVariable Long dealerId) {
        return ResponseEntity.ok(paymentService.getInvoicesByDealer(dealerId));
    }
}
