package com.cropdeal.transaction.service;

import com.cropdeal.transaction.client.DealerClient;
import com.cropdeal.transaction.client.FarmerClient;
import com.cropdeal.transaction.model.Invoice;
import com.cropdeal.transaction.model.PaymentEvent;
import com.cropdeal.transaction.model.Receipt;
import com.cropdeal.transaction.repository.InvoiceRepository;
import com.cropdeal.transaction.repository.PaymentEventRepository;
import com.cropdeal.transaction.repository.ReceiptRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Service
public class PaymentService {

    private static final Logger logger = LoggerFactory.getLogger(PaymentService.class);

    private final PaymentEventRepository paymentEventRepository;
    private final ReceiptRepository receiptRepository;
    private final InvoiceRepository invoiceRepository;
    private final FarmerClient farmerClient;
    private final DealerClient dealerClient;

    @org.springframework.beans.factory.annotation.Autowired(required = false)
    private RabbitTemplate rabbitTemplate;

    public PaymentService(PaymentEventRepository paymentEventRepository,
                          ReceiptRepository receiptRepository,
                          InvoiceRepository invoiceRepository,
                          FarmerClient farmerClient,
                          DealerClient dealerClient) {
        this.paymentEventRepository = paymentEventRepository;
        this.receiptRepository = receiptRepository;
        this.invoiceRepository = invoiceRepository;
        this.farmerClient = farmerClient;
        this.dealerClient = dealerClient;
    }

    @Transactional
    public PaymentEvent publishPayment(PaymentEvent event) {
        // Try to get farmer and dealer names from their services
        try {
            Map<String, Object> farmer = farmerClient.getFarmer(event.getFarmerId());
            event.setFarmerName(farmer.get("name").toString());
        } catch (RuntimeException e) {
            logger.warn("Could not fetch farmer name for id {}: {}", event.getFarmerId(), e.getMessage(), e);
        }

        try {
            Map<String, Object> dealer = dealerClient.getDealer(event.getDealerId());
            event.setDealerName(dealer.get("name").toString());
        } catch (RuntimeException e) {
            logger.warn("Could not fetch dealer name for id {}: {}", event.getDealerId(), e.getMessage(), e);
        }

        // Save the payment event (event sourcing - append only)
        PaymentEvent saved = paymentEventRepository.save(event);
        logger.info("Saved payment event {}", saved.getId());

        // Auto-generate receipt for farmer
        Receipt receipt = new Receipt();
        receipt.setPaymentEventId(saved.getId());
        receipt.setFarmerId(saved.getFarmerId());
        receipt.setFarmerName(saved.getFarmerName());
        receipt.setDealerId(saved.getDealerId());
        receipt.setDealerName(saved.getDealerName());
        receipt.setCropType(saved.getCropType());
        receipt.setQuantity(saved.getQuantity());
        receipt.setAmount(saved.getAmount());
        receiptRepository.save(receipt);

        // Auto-generate invoice for dealer
        Invoice invoice = new Invoice();
        invoice.setPaymentEventId(saved.getId());
        invoice.setFarmerId(saved.getFarmerId());
        invoice.setFarmerName(saved.getFarmerName());
        invoice.setDealerId(saved.getDealerId());
        invoice.setDealerName(saved.getDealerName());
        invoice.setCropType(saved.getCropType());
        invoice.setQuantity(saved.getQuantity());
        invoice.setTotalAmount(saved.getAmount());
        invoiceRepository.save(invoice);

        // Publish to RabbitMQ (optional - degrades gracefully)
        try {
            if (rabbitTemplate != null) {
                rabbitTemplate.convertAndSend("cropdeal.payment.events", saved);
                logger.info("Published payment event {} to RabbitMQ", saved.getId());
            }
        } catch (RuntimeException e) {
            logger.warn("RabbitMQ not available, skipping publish: {}", e.getMessage(), e);
        }

        return saved;
    }

    public List<PaymentEvent> getAllPayments() {
        return paymentEventRepository.findAll();
    }

    public PaymentEvent getPayment(Long id) {
        return paymentEventRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found"));
    }

    public List<Receipt> getReceiptsByFarmer(Long farmerId) {
        return receiptRepository.findByFarmerId(farmerId);
    }

    public List<Invoice> getInvoicesByDealer(Long dealerId) {
        return invoiceRepository.findByDealerId(dealerId);
    }

    @Async
    public CompletableFuture<PaymentEvent> publishPaymentAsync(PaymentEvent event) {
        return CompletableFuture.completedFuture(publishPayment(event));
    }
}
