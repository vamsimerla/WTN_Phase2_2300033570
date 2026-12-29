package com.novacart.payment.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "payments")
public class Payment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "transaction_ref", nullable = false, unique = true, length = 60)
    private String transactionRef;
    @Column(name = "order_id", nullable = false)
    private Long orderId;
    @Column(name = "order_number", nullable = false, length = 40)
    private String orderNumber;
    @Column(name = "auth_user_id", nullable = false)
    private Long authUserId;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;
    @Column(nullable = false, length = 10)
    private String currency = "INR";
    @Column(name = "payment_method", nullable = false, length = 40)
    private String paymentMethod;
    @Column(nullable = false, length = 30)
    private String status;
    @Column(name = "masked_details", length = 120)
    private String maskedDetails;
    @Column(name = "failure_reason", length = 255)
    private String failureReason;
    @Column(nullable = false)
    private boolean simulated = true;
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public String getTransactionRef() { return transactionRef; }
    public void setTransactionRef(String transactionRef) { this.transactionRef = transactionRef; }
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public String getOrderNumber() { return orderNumber; }
    public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }
    public Long getAuthUserId() { return authUserId; }
    public void setAuthUserId(Long authUserId) { this.authUserId = authUserId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getCurrency() { return currency; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getMaskedDetails() { return maskedDetails; }
    public void setMaskedDetails(String maskedDetails) { this.maskedDetails = maskedDetails; }
    public String getFailureReason() { return failureReason; }
    public void setFailureReason(String failureReason) { this.failureReason = failureReason; }
    public boolean isSimulated() { return simulated; }
    public Instant getCreatedAt() { return createdAt; }
}
