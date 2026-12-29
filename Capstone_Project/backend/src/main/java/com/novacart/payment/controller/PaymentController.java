package com.novacart.payment.controller;

import com.novacart.payment.entity.Payment;
import com.novacart.payment.repository.PaymentRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@Tag(name = "Payments (Simulated)", description = "Simulated payment ledger for academic demonstration")
public class PaymentController {
    private final PaymentRepository repo;

    public PaymentController(PaymentRepository repo) { this.repo = repo; }

    @GetMapping public List<Payment> listAll() { return repo.findAll(); }
    @GetMapping("/order/{orderId}")
    public ResponseEntity<Payment> byOrder(@PathVariable Long orderId) {
        return repo.findByOrderId(orderId).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
    @GetMapping("/user/{userId}")
    public List<Payment> byUser(@PathVariable Long userId) {
        return repo.findByAuthUserIdOrderByCreatedAtDesc(userId);
    }
}
