package com.novacart.delivery.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "shipments")
public class Shipment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "tracking_number", nullable = false, unique = true, length = 60)
    private String trackingNumber;
    @Column(name = "order_id", nullable = false, unique = true)
    private Long orderId;
    @Column(name = "order_number", nullable = false, length = 40)
    private String orderNumber;
    @Column(name = "auth_user_id", nullable = false)
    private Long authUserId;
    @Column(nullable = false, length = 80)
    private String carrier = "NovaExpress Logistics";
    @Column(nullable = false, length = 40)
    private String status = "PLACED";
    @Column(name = "destination_city", nullable = false, length = 100)
    private String destinationCity;
    @Column(name = "destination_state", nullable = false, length = 100)
    private String destinationState;
    @Column(name = "estimated_delivery_date")
    private LocalDate estimatedDeliveryDate;
    @OneToMany(mappedBy = "shipment", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("eventTime ASC")
    @JsonManagedReference
    private List<TrackingEvent> events = new ArrayList<>();
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    @PreUpdate public void onUpdate() { this.updatedAt = Instant.now(); }

    public Long getId() { return id; }
    public String getTrackingNumber() { return trackingNumber; }
    public void setTrackingNumber(String trackingNumber) { this.trackingNumber = trackingNumber; }
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public String getOrderNumber() { return orderNumber; }
    public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }
    public Long getAuthUserId() { return authUserId; }
    public void setAuthUserId(Long authUserId) { this.authUserId = authUserId; }
    public String getCarrier() { return carrier; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getDestinationCity() { return destinationCity; }
    public void setDestinationCity(String destinationCity) { this.destinationCity = destinationCity; }
    public String getDestinationState() { return destinationState; }
    public void setDestinationState(String destinationState) { this.destinationState = destinationState; }
    public LocalDate getEstimatedDeliveryDate() { return estimatedDeliveryDate; }
    public void setEstimatedDeliveryDate(LocalDate estimatedDeliveryDate) { this.estimatedDeliveryDate = estimatedDeliveryDate; }
    public List<TrackingEvent> getEvents() { return events; }
    public Instant getUpdatedAt() { return updatedAt; }
}
