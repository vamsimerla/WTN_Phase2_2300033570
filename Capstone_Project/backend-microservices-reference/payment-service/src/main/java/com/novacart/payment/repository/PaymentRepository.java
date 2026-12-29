package com.novacart.payment.repository;

import com.novacart.payment.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByAuthUserIdOrderByCreatedAtDesc(Long authUserId);
    Optional<Payment> findByOrderId(Long orderId);
}
