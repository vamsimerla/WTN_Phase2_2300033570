package com.novacart.delivery.controller;

import com.novacart.delivery.entity.Shipment;
import com.novacart.delivery.repository.ShipmentRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/deliveries")
@Tag(name = "Delivery & Tracking", description = "Shipment status and tracking timeline")
public class DeliveryController {
    private final ShipmentRepository repo;

    public DeliveryController(ShipmentRepository repo) { this.repo = repo; }

    @GetMapping public List<Shipment> all() { return repo.findAll(); }
    @GetMapping("/order/{orderId}")
    public ResponseEntity<Shipment> byOrder(@PathVariable Long orderId) {
        return repo.findByOrderId(orderId).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
    @GetMapping("/track/{trackingNumber}")
    public ResponseEntity<Shipment> byTracking(@PathVariable String trackingNumber) {
        return repo.findByTrackingNumber(trackingNumber).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
}
