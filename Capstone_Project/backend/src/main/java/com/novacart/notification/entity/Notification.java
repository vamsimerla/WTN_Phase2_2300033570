package com.novacart.notification.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "notifications")
public class Notification {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "auth_user_id", nullable = false)
    private Long authUserId;
    @Column(name = "recipient_email", length = 160)
    private String recipientEmail;
    @Column(nullable = false, length = 20)
    private String channel = "EMAIL_SIMULATED";
    @Column(name = "event_type", nullable = false, length = 60)
    private String eventType;
    @Column(nullable = false, length = 200)
    private String subject;
    @Column(nullable = false, columnDefinition = "TEXT")
    private String message;
    @Column(name = "reference_id", length = 80)
    private String referenceId;
    @Column(name = "is_read", nullable = false)
    private boolean read = false;
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public Notification() {}
    public Notification(Long authUserId, String email, String eventType, String subject, String message, String refId) {
        this.authUserId = authUserId; this.recipientEmail = email; this.eventType = eventType;
        this.subject = subject; this.message = message; this.referenceId = refId;
    }

    public Long getId() { return id; }
    public Long getAuthUserId() { return authUserId; }
    public String getRecipientEmail() { return recipientEmail; }
    public String getChannel() { return channel; }
    public String getEventType() { return eventType; }
    public String getSubject() { return subject; }
    public String getMessage() { return message; }
    public String getReferenceId() { return referenceId; }
    public boolean isRead() { return read; }
    public void setRead(boolean read) { this.read = read; }
    public Instant getCreatedAt() { return createdAt; }
}
