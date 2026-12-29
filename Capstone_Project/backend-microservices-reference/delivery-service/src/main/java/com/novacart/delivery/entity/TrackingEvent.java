package com.novacart.delivery.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "tracking_events")
public class TrackingEvent {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipment_id", nullable = false)
    @JsonBackReference
    private Shipment shipment;
    @Column(nullable = false, length = 40)
    private String status;
    @Column(nullable = false, length = 140)
    private String location;
    @Column(nullable = false, length = 300)
    private String description;
    @Column(name = "event_time", nullable = false)
    private Instant eventTime = Instant.now();

    public TrackingEvent() {}
    public TrackingEvent(Shipment shipment, String status, String location, String description) {
        this.shipment = shipment;
        this.status = status;
        this.location = location;
        this.description = description;
    }

    public Long getId() { return id; }
    public String getStatus() { return status; }
    public String getLocation() { return location; }
    public String getDescription() { return description; }
    public Instant getEventTime() { return eventTime; }
}
