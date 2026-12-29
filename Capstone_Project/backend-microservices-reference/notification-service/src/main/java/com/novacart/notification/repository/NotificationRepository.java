package com.novacart.notification.repository;

import com.novacart.notification.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByAuthUserIdOrderByCreatedAtDesc(Long authUserId);
    List<Notification> findAllByOrderByCreatedAtDesc();
}
