package com.novacart.payment;

import com.novacart.payment.controller.PaymentController;
import com.novacart.payment.entity.Payment;
import com.novacart.payment.repository.PaymentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class PaymentControllerTest {
    private final PaymentRepository repo = mock(PaymentRepository.class);
    @SuppressWarnings("unchecked")
    private final KafkaTemplate<String, String> kafka = mock(KafkaTemplate.class);
    private final PaymentController controller = new PaymentController(repo, kafka);

    @Test
    void approvesValidSimulatedCard() {
        when(repo.save(any(Payment.class))).thenAnswer(inv -> inv.getArgument(0));
        Payment p = controller.process(new PaymentController.ProcessPaymentRequest(
                1L, "NC-2026-1001", 2L, BigDecimal.valueOf(5499), "SIMULATED_CARD", "VISA **** 4242"));
        assertEquals("COMPLETED", p.getStatus());
        assertTrue(p.isSimulated());
        assertTrue(p.getTransactionRef().startsWith("PAY-SIM-"));
    }

    @Test
    void declinesTestCardEndingIn0000() {
        when(repo.save(any(Payment.class))).thenAnswer(inv -> inv.getArgument(0));
        Payment p = controller.process(new PaymentController.ProcessPaymentRequest(
                2L, "NC-2026-1002", 2L, BigDecimal.valueOf(2500), "SIMULATED_CARD", "VISA **** 0000"));
        assertEquals("FAILED", p.getStatus());
        assertNotNull(p.getFailureReason());
    }
}
