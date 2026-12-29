package com.novacart.payment.controller;

import com.novacart.payment.entity.Payment;
import com.novacart.payment.repository.PaymentRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/payments")
@Tag(name = "Payments (Simulated)", description = "Academic simulated payment gateway — never processes real money")
public class PaymentController {
    private static final Logger log = LoggerFactory.getLogger(PaymentController.class);
    private final PaymentRepository repo;
    private final KafkaTemplate<String, String> kafkaTemplate;

    public PaymentController(PaymentRepository repo, KafkaTemplate<String, String> kafkaTemplate) {
        this.repo = repo;
        this.kafkaTemplate = kafkaTemplate;
    }

    public record ProcessPaymentRequest(
            Long orderId, String orderNumber, Long authUserId,
            BigDecimal amount, String paymentMethod, String maskedDetails
    ) {}

    @PostMapping("/process")
    @Operation(summary = "Process a simulated payment (details ending in 0000 simulate a decline)")
    public Payment process(@RequestBody ProcessPaymentRequest req) {
        Payment p = new Payment();
        p.setTransactionRef("PAY-SIM-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        p.setOrderId(req.orderId());
        p.setOrderNumber(req.orderNumber());
        p.setAuthUserId(req.authUserId());
        p.setAmount(req.amount());
        p.setPaymentMethod(req.paymentMethod() == null ? "SIMULATED_CARD" : req.paymentMethod());
        p.setMaskedDetails(req.maskedDetails() == null ? "VISA **** 4242" : req.maskedDetails());

        if (req.maskedDetails() != null && req.maskedDetails().trim().endsWith("0000")) {
            p.setStatus("FAILED");
            p.setFailureReason("Simulated bank decline triggered by test card ending in 0000.");
        } else if ("CASH_ON_DELIVERY".equalsIgnoreCase(p.getPaymentMethod())) {
            p.setStatus("PENDING_COD");
        } else {
            p.setStatus("COMPLETED");
        }
        p = repo.save(p);

        try {
            kafkaTemplate.send("payment-events", p.getOrderNumber(),
                    "{\"transactionRef\":\"" + p.getTransactionRef() + "\",\"status\":\"" + p.getStatus() + "\"}");
        } catch (Exception ex) {
            log.warn("Kafka unavailable for payment event: {}", ex.getMessage());
        }
        return p;
    }

    @GetMapping
    public List<Payment> listAll() { return repo.findAll(); }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<Payment> byOrder(@PathVariable Long orderId) {
        return repo.findByOrderId(orderId).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/user/{userId}")
    public List<Payment> byUser(@PathVariable Long userId) {
        return repo.findByAuthUserIdOrderByCreatedAtDesc(userId);
    }
}
