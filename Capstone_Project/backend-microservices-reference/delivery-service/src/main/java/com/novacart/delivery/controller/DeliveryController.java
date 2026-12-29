package com.novacart.delivery.controller;

import com.novacart.delivery.entity.Shipment;
import com.novacart.delivery.entity.TrackingEvent;
import com.novacart.delivery.repository.ShipmentRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Random;

@RestController
@RequestMapping("/api/deliveries")
@Tag(name = "Delivery & Tracking", description = "Shipment creation and real-time order tracking timeline")
public class DeliveryController {
    private static final Logger log = LoggerFactory.getLogger(DeliveryController.class);
    private final ShipmentRepository repo;

    public DeliveryController(ShipmentRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<Shipment> listAll() { return repo.findAll(); }

    @GetMapping("/order/{orderId}")
    @Operation(summary = "Get shipment and tracking timeline for an order")
    public ResponseEntity<Shipment> byOrder(@PathVariable Long orderId) {
        return repo.findByOrderId(orderId).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/track/{trackingNumber}")
    public ResponseEntity<Shipment> byTracking(@PathVariable String trackingNumber) {
        return repo.findByTrackingNumber(trackingNumber).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Create shipment when an order is placed")
    public ResponseEntity<Shipment> create(@RequestBody Map<String, Object> body) {
        Long orderId = ((Number) body.get("orderId")).longValue();
        return repo.findByOrderId(orderId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> {
                    Shipment s = new Shipment();
                    s.setOrderId(orderId);
                    s.setOrderNumber(String.valueOf(body.get("orderNumber")));
                    s.setAuthUserId(((Number) body.get("authUserId")).longValue());
                    s.setTrackingNumber("NVX-" + (10000000 + new Random().nextInt(89999999)));
                    s.setDestinationCity(String.valueOf(body.getOrDefault("destinationCity", "Hyderabad")));
                    s.setDestinationState(String.valueOf(body.getOrDefault("destinationState", "Telangana")));
                    s.setEstimatedDeliveryDate(LocalDate.now().plusDays(4));
                    s.setStatus("PLACED");
                    s.getEvents().add(new TrackingEvent(s, "PLACED", "Hyderabad Fulfillment Hub", "Order received and confirmed for packing."));
                    return ResponseEntity.status(HttpStatus.CREATED).body(repo.save(s));
                });
    }

    @PostMapping("/order/{orderId}/status")
    @Operation(summary = "Append a new tracking status event")
    public ResponseEntity<Shipment> addStatus(@PathVariable Long orderId, @RequestBody Map<String, String> body) {
        return repo.findByOrderId(orderId).map(s -> {
            String status = body.getOrDefault("status", "PACKED").toUpperCase();
            String location = body.getOrDefault("location", "NovaExpress Hub");
            String desc = body.getOrDefault("description", "Status updated to " + status);
            s.setStatus(status);
            s.getEvents().add(new TrackingEvent(s, status, location, desc));
            return ResponseEntity.ok(repo.save(s));
        }).orElse(ResponseEntity.notFound().build());
    }

    @KafkaListener(topics = "order-placed-events", groupId = "delivery-service-group")
    public void onOrderPlaced(String payload) {
        log.info("[Kafka Consumer] DeliveryService received order-placed event: {}", payload);
    }
}
