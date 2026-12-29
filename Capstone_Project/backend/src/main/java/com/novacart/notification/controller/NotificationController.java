package com.novacart.notification.controller;

import com.novacart.notification.entity.Notification;
import com.novacart.notification.repository.NotificationRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@Tag(name = "Notifications", description = "Simulated order and delivery notifications")
public class NotificationController {
    private final NotificationRepository repo;

    public NotificationController(NotificationRepository repo) { this.repo = repo; }

    @GetMapping public List<Notification> all() { return repo.findAllByOrderByCreatedAtDesc(); }
    @GetMapping("/user/{userId}")
    public List<Notification> byUser(@PathVariable Long userId) {
        return repo.findByAuthUserIdOrderByCreatedAtDesc(userId);
    }
}
