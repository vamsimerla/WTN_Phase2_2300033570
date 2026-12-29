package com.novacart.delivery.service;

import com.novacart.delivery.entity.Shipment;
import com.novacart.delivery.entity.TrackingEvent;
import com.novacart.delivery.repository.ShipmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Random;

@Service
public class DeliveryService {
    private final ShipmentRepository repo;

    public DeliveryService(ShipmentRepository repo) { this.repo = repo; }

    @Transactional
    public Shipment createShipment(Long orderId, String orderNumber, Long authUserId, String city, String state) {
        return repo.findByOrderId(orderId).orElseGet(() -> {
            Shipment s = new Shipment();
            s.setOrderId(orderId);
            s.setOrderNumber(orderNumber);
            s.setAuthUserId(authUserId);
            s.setTrackingNumber("NVX-" + (10000000 + new Random().nextInt(89999999)));
            s.setDestinationCity(city == null ? "Hyderabad" : city);
            s.setDestinationState(state == null ? "Telangana" : state);
            s.setEstimatedDeliveryDate(LocalDate.now().plusDays(4));
            s.setStatus("PLACED");
            s.getEvents().add(new TrackingEvent(s, "PLACED", "Hyderabad Fulfillment Hub",
                    "Order confirmed and queued for packing."));
            return repo.save(s);
        });
    }

    @Transactional
    public void appendStatus(Long orderId, String status, String location, String description) {
        repo.findByOrderId(orderId).ifPresent(s -> {
            s.setStatus(status);
            s.getEvents().add(new TrackingEvent(s, status, location, description));
            repo.save(s);
        });
    }
}
