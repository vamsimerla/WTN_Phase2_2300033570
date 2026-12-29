package com.novacart.payment.service;

import com.novacart.payment.entity.Payment;
import com.novacart.payment.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class PaymentService {
    private final PaymentRepository repo;

    public PaymentService(PaymentRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public Payment processSimulated(
            Long orderId, String orderNumber, Long authUserId,
            BigDecimal amount, String paymentMethod, String maskedDetails) {
        Payment p = new Payment();
        p.setTransactionRef("PAY-SIM-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        p.setOrderId(orderId);
        p.setOrderNumber(orderNumber);
        p.setAuthUserId(authUserId);
        p.setAmount(amount);
        p.setPaymentMethod(paymentMethod == null ? "SIMULATED_CARD" : paymentMethod);
        p.setMaskedDetails(maskedDetails == null ? "VISA **** 4242" : maskedDetails);

        if (maskedDetails != null && maskedDetails.trim().endsWith("0000")) {
            p.setStatus("FAILED");
            p.setFailureReason("Simulated bank decline triggered by test details ending in 0000.");
        } else if ("CASH_ON_DELIVERY".equalsIgnoreCase(p.getPaymentMethod())) {
            p.setStatus("PENDING_COD");
        } else {
            p.setStatus("COMPLETED");
        }
        return repo.save(p);
    }
}
