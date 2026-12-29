package com.novacart.notification.controller;

import com.novacart.notification.entity.Notification;
import com.novacart.notification.repository.NotificationRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@Tag(name = "Notifications", description = "Kafka-driven simulated customer notifications")
public class NotificationController {
    private static final Logger log = LoggerFactory.getLogger(NotificationController.class);
    private final NotificationRepository repo;

    public NotificationController(NotificationRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<Notification> all() { return repo.findAllByOrderByCreatedAtDesc(); }

    @GetMapping("/user/{userId}")
    public List<Notification> byUser(@PathVariable Long userId) {
        return repo.findByAuthUserIdOrderByCreatedAtDesc(userId);
    }

    @PostMapping("/internal")
    public Notification createInternal(@RequestBody Map<String, Object> body) {
        Notification n = new Notification();
        n.setAuthUserId(((Number) body.getOrDefault("authUserId", 0)).longValue());
        n.setRecipientEmail(String.valueOf(body.getOrDefault("recipientEmail", "")));
        n.setEventType(String.valueOf(body.getOrDefault("eventType", "ORDER_UPDATE")));
        n.setSubject(String.valueOf(body.getOrDefault("subject", "NovaCart Notification")));
        n.setMessage(String.valueOf(body.getOrDefault("message", "")));
        n.setReferenceId(String.valueOf(body.getOrDefault("referenceId", "")));
        return repo.save(n);
    }

    @KafkaListener(topics = {"order-placed-events", "order-status-events", "payment-events"}, groupId = "notification-service-group")
    public void onKafkaEvent(String payload) {
        log.info("[Kafka Consumer] NotificationService received event: {}", payload);
        Notification n = new Notification();
        n.setAuthUserId(0L);
        n.setEventType("KAFKA_EVENT");
        n.setSubject("Async Event Received");
        n.setMessage(payload);
        repo.save(n);
    }
}
