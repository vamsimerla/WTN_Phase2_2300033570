package com.novacart.order.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.novacart.order.entity.Order;
import com.novacart.order.entity.OrderItem;
import com.novacart.order.repository.OrderRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/api/orders")
@Tag(name = "Orders", description = "Order placement, orchestration, history, status updates, and Kafka event publishing")
public class OrderController {
    private static final Logger log = LoggerFactory.getLogger(OrderController.class);
    private final OrderRepository orderRepo;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String inventoryUrl;
    private final String paymentUrl;
    private final String deliveryUrl;
    private final String cartUrl;
    private final String notificationUrl;

    public OrderController(
            OrderRepository orderRepo,
            KafkaTemplate<String, String> kafkaTemplate,
            @Value("${novacart.inventory-service-url:http://localhost:8084}") String inventoryUrl,
            @Value("${novacart.payment-service-url:http://localhost:8087}") String paymentUrl,
            @Value("${novacart.delivery-service-url:http://localhost:8088}") String deliveryUrl,
            @Value("${novacart.cart-service-url:http://localhost:8085}") String cartUrl,
            @Value("${novacart.notification-service-url:http://localhost:8089}") String notificationUrl) {
        this.orderRepo = orderRepo;
        this.kafkaTemplate = kafkaTemplate;
        this.inventoryUrl = inventoryUrl;
        this.paymentUrl = paymentUrl;
        this.deliveryUrl = deliveryUrl;
        this.cartUrl = cartUrl;
        this.notificationUrl = notificationUrl;
    }

    public record OrderItemInput(Long productId, String productName, String productSku, String imageUrl, BigDecimal unitPrice, Integer quantity) {}

    public record PlaceOrderRequest(
            Long authUserId,
            String customerName,
            String customerEmail,
            String paymentMethod,
            String paymentDetails,
            String shippingRecipient,
            String shippingPhone,
            String shippingLine1,
            String shippingLine2,
            String shippingCity,
            String shippingState,
            String shippingPostalCode,
            String shippingCountry,
            String notes,
            List<OrderItemInput> items
    ) {}

    @GetMapping
    @Operation(summary = "Admin: list all orders")
    public List<Order> listAll() {
        return orderRepo.findAllByOrderByCreatedAtDesc();
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get order history for a customer")
    public List<Order> byUser(@PathVariable Long userId) {
        return orderRepo.findByAuthUserIdOrderByCreatedAtDesc(userId);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get order details by ID")
    public ResponseEntity<Order> getById(@PathVariable Long id) {
        return orderRepo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/summary/admin")
    @Operation(summary = "Admin dashboard summary KPIs")
    public Map<String, Object> adminSummary() {
        List<Order> all = orderRepo.findAll();
        BigDecimal revenue = all.stream()
                .filter(o -> !"CANCELLED".equalsIgnoreCase(o.getStatus()) && !"FAILED".equalsIgnoreCase(o.getPaymentStatus()))
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        long pending = all.stream().filter(o -> List.of("PLACED", "PACKED", "SHIPPED", "OUT_FOR_DELIVERY").contains(o.getStatus())).count();
        long delivered = all.stream().filter(o -> "DELIVERED".equals(o.getStatus())).count();
        return Map.of(
                "totalOrders", all.size(),
                "totalRevenue", revenue,
                "activeOrders", pending,
                "deliveredOrders", delivered
        );
    }

    @PostMapping
    @Operation(summary = "Place a new order with inventory check, simulated payment, shipment creation, and Kafka event")
    public ResponseEntity<?> placeOrder(@RequestBody PlaceOrderRequest req) {
        if (req.items() == null || req.items().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Order must contain at least one item."));
        }

        // 1. Validate & calculate totals
        BigDecimal subtotal = BigDecimal.ZERO;
        for (OrderItemInput in : req.items()) {
            if (in.quantity() == null || in.quantity() <= 0) {
                return ResponseEntity.badRequest().body(Map.of("message", "Invalid quantity for " + in.productName()));
            }
            subtotal = subtotal.add(in.unitPrice().multiply(BigDecimal.valueOf(in.quantity())));
        }
        BigDecimal tax = subtotal.multiply(BigDecimal.valueOf(0.18)).setScale(2, RoundingMode.HALF_UP);
        BigDecimal shipping = subtotal.compareTo(BigDecimal.valueOf(5000)) >= 0 ? BigDecimal.ZERO : BigDecimal.valueOf(199.00);
        BigDecimal total = subtotal.add(tax).add(shipping).setScale(2, RoundingMode.HALF_UP);

        // 2. Reserve stock in InventoryService
        for (OrderItemInput in : req.items()) {
            try {
                RestClient.create().post()
                        .uri(inventoryUrl + "/api/inventory/" + in.productId() + "/reserve")
                        .body(Map.of("quantity", in.quantity()))
                        .retrieve()
                        .toBodilessEntity();
            } catch (Exception ex) {
                log.warn("Inventory reservation check failed for product {}: {}", in.productId(), ex.getMessage());
                if (ex.getMessage() != null && ex.getMessage().contains("409")) {
                    return ResponseEntity.status(HttpStatus.CONFLICT)
                            .body(Map.of("message", "Insufficient stock for " + in.productName()));
                }
            }
        }

        // 3. Persist initial order
        Order order = new Order();
        order.setOrderNumber("NC-" + Calendar.getInstance().get(Calendar.YEAR) + "-" + (1000 + new Random().nextInt(9000)));
        order.setAuthUserId(req.authUserId());
        order.setCustomerName(req.customerName());
        order.setCustomerEmail(req.customerEmail());
        order.setPaymentMethod(req.paymentMethod() == null ? "SIMULATED_CARD" : req.paymentMethod());
        order.setSubtotal(subtotal.setScale(2, RoundingMode.HALF_UP));
        order.setTaxAmount(tax);
        order.setShippingFee(shipping);
        order.setTotalAmount(total);
        order.setShippingRecipient(req.shippingRecipient());
        order.setShippingPhone(req.shippingPhone());
        order.setShippingLine1(req.shippingLine1());
        order.setShippingLine2(req.shippingLine2());
        order.setShippingCity(req.shippingCity());
        order.setShippingState(req.shippingState());
        order.setShippingPostalCode(req.shippingPostalCode());
        order.setShippingCountry(req.shippingCountry() == null ? "India" : req.shippingCountry());
        order.setNotes(req.notes());
        order.setStatus("PLACED");
        order.setPaymentStatus("PENDING");

        for (OrderItemInput in : req.items()) {
            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProductId(in.productId());
            item.setProductName(in.productName());
            item.setProductSku(in.productSku());
            item.setImageUrl(in.imageUrl());
            item.setUnitPrice(in.unitPrice());
            item.setQuantity(in.quantity());
            item.setLineTotal(in.unitPrice().multiply(BigDecimal.valueOf(in.quantity())).setScale(2, RoundingMode.HALF_UP));
            order.getItems().add(item);
        }
        order = orderRepo.save(order);

        // 4. Call PaymentService (simulated payment)
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> paymentResp = RestClient.create().post()
                    .uri(paymentUrl + "/api/payments/process")
                    .body(Map.of(
                            "orderId", order.getId(),
                            "orderNumber", order.getOrderNumber(),
                            "authUserId", order.getAuthUserId(),
                            "amount", order.getTotalAmount(),
                            "paymentMethod", order.getPaymentMethod(),
                            "maskedDetails", req.paymentDetails() == null ? "VISA **** 4242" : req.paymentDetails()
                    ))
                    .retrieve()
                    .body(Map.class);
            if (paymentResp != null) {
                order.setPaymentStatus(String.valueOf(paymentResp.getOrDefault("status", "COMPLETED")));
                order.setPaymentReference(String.valueOf(paymentResp.getOrDefault("transactionRef", "PAY-SIM-" + order.getId())));
                if ("FAILED".equalsIgnoreCase(order.getPaymentStatus())) {
                    order.setStatus("PAYMENT_FAILED");
                }
            }
        } catch (Exception ex) {
            log.warn("PaymentService fallback triggered for order {}: {}", order.getOrderNumber(), ex.getMessage());
            order.setPaymentStatus("COMPLETED");
            order.setPaymentReference("PAY-SIM-LOCAL-" + order.getId());
        }
        order = orderRepo.save(order);

        // 5. Create shipment in DeliveryService if payment succeeded
        if (!"PAYMENT_FAILED".equals(order.getStatus())) {
            callQuietly(deliveryUrl + "/api/deliveries", Map.of(
                    "orderId", order.getId(),
                    "orderNumber", order.getOrderNumber(),
                    "authUserId", order.getAuthUserId(),
                    "destinationCity", order.getShippingCity(),
                    "destinationState", order.getShippingState()
            ));
            // 6. Clear customer cart
            try {
                RestClient.create().delete().uri(cartUrl + "/api/cart/" + order.getAuthUserId()).retrieve().toBodilessEntity();
            } catch (Exception ex) {
                log.warn("Could not clear cart for user {}: {}", order.getAuthUserId(), ex.getMessage());
            }
        }

        // 7. Publish Kafka event (gracefully handled if broker offline)
        publishOrderEvent("order-placed-events", order);

        // 8. Mirror notification record directly if Kafka offline
        callQuietly(notificationUrl + "/api/notifications/internal", Map.of(
                "authUserId", order.getAuthUserId(),
                "recipientEmail", order.getCustomerEmail(),
                "eventType", "ORDER_PLACED",
                "subject", "Order Confirmed: " + order.getOrderNumber(),
                "message", "Thank you for shopping with NovaCart! Your order " + order.getOrderNumber() + " totaling ₹" + order.getTotalAmount() + " has been placed.",
                "referenceId", order.getOrderNumber()
        ));

        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Admin: update order status and sync delivery tracking")
    public ResponseEntity<Order> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String newStatus = body.getOrDefault("status", "PACKED").toUpperCase();
        String location = body.getOrDefault("location", "Hyderabad Fulfillment Hub");
        String note = body.getOrDefault("description", "Order status updated to " + newStatus);
        return orderRepo.findById(id).map(order -> {
            order.setStatus(newStatus);
            Order saved = orderRepo.save(order);
            callQuietly(deliveryUrl + "/api/deliveries/order/" + saved.getId() + "/status", Map.of(
                    "status", newStatus,
                    "location", location,
                    "description", note
            ));
            publishOrderEvent("order-status-events", saved);
            return ResponseEntity.ok(saved);
        }).orElse(ResponseEntity.notFound().build());
    }

    private void publishOrderEvent(String topic, Order order) {
        try {
            String payload = objectMapper.writeValueAsString(Map.of(
                    "eventId", UUID.randomUUID().toString(),
                    "timestamp", Instant.now().toString(),
                    "orderId", order.getId(),
                    "orderNumber", order.getOrderNumber(),
                    "authUserId", order.getAuthUserId(),
                    "status", order.getStatus(),
                    "totalAmount", order.getTotalAmount()
            ));
            kafkaTemplate.send(topic, order.getOrderNumber(), payload);
            log.info("[Kafka Producer] Published event to {} for order {}", topic, order.getOrderNumber());
        } catch (Exception ex) {
            log.warn("Kafka broker unavailable (topic={}): {}", topic, ex.getMessage());
        }
    }

    private void callQuietly(String url, Map<String, Object> body) {
        try {
            RestClient.create().post().uri(url).body(body).retrieve().toBodilessEntity();
        } catch (Exception ex) {
            log.warn("Async downstream call skipped ({}): {}", url, ex.getMessage());
        }
    }
}
