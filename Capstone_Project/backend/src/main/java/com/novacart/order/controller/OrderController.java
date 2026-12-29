package com.novacart.order.controller;

import com.novacart.cart.service.CartService;
import com.novacart.delivery.service.DeliveryService;
import com.novacart.inventory.service.InventoryService;
import com.novacart.notification.entity.Notification;
import com.novacart.notification.repository.NotificationRepository;
import com.novacart.order.entity.Order;
import com.novacart.order.entity.OrderItem;
import com.novacart.order.repository.OrderRepository;
import com.novacart.payment.entity.Payment;
import com.novacart.payment.service.PaymentService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@RestController
@RequestMapping("/api/orders")
@Tag(name = "Orders", description = "End-to-end order placement, simulated payment, tracking sync, and admin KPIs")
public class OrderController {
    private final OrderRepository orderRepo;
    private final InventoryService inventoryService;
    private final PaymentService paymentService;
    private final DeliveryService deliveryService;
    private final CartService cartService;
    private final NotificationRepository notificationRepo;

    public OrderController(
            OrderRepository orderRepo,
            InventoryService inventoryService,
            PaymentService paymentService,
            DeliveryService deliveryService,
            CartService cartService,
            NotificationRepository notificationRepo) {
        this.orderRepo = orderRepo;
        this.inventoryService = inventoryService;
        this.paymentService = paymentService;
        this.deliveryService = deliveryService;
        this.cartService = cartService;
        this.notificationRepo = notificationRepo;
    }

    public record OrderItemInput(Long productId, String productName, String productSku, String imageUrl, BigDecimal unitPrice, Integer quantity) {}
    public record PlaceOrderRequest(
            Long authUserId, String customerName, String customerEmail,
            String paymentMethod, String paymentDetails,
            String shippingRecipient, String shippingPhone,
            String shippingLine1, String shippingLine2,
            String shippingCity, String shippingState, String shippingPostalCode, String shippingCountry,
            String notes, List<OrderItemInput> items
    ) {}

    @GetMapping public List<Order> listAll() { return orderRepo.findAllByOrderByCreatedAtDesc(); }
    @GetMapping("/user/{userId}")
    public List<Order> byUser(@PathVariable Long userId) { return orderRepo.findByAuthUserIdOrderByCreatedAtDesc(userId); }
    @GetMapping("/{id}")
    public ResponseEntity<Order> byId(@PathVariable Long id) {
        return orderRepo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/summary/admin")
    public Map<String, Object> adminSummary() {
        List<Order> all = orderRepo.findAll();
        BigDecimal revenue = all.stream()
                .filter(o -> !"CANCELLED".equalsIgnoreCase(o.getStatus()) && !"FAILED".equalsIgnoreCase(o.getPaymentStatus()))
                .map(Order::getTotalAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        long active = all.stream().filter(o -> List.of("PLACED", "PACKED", "SHIPPED", "OUT_FOR_DELIVERY").contains(o.getStatus())).count();
        long delivered = all.stream().filter(o -> "DELIVERED".equalsIgnoreCase(o.getStatus())).count();
        return Map.of("totalOrders", all.size(), "totalRevenue", revenue, "activeOrders", active, "deliveredOrders", delivered);
    }

    @PostMapping
    @Transactional
    public ResponseEntity<Order> placeOrder(@RequestBody PlaceOrderRequest req) {
        if (req.items() == null || req.items().isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one item.");
        }
        BigDecimal subtotal = BigDecimal.ZERO;
        for (OrderItemInput in : req.items()) {
            if (in.quantity() == null || in.quantity() <= 0) {
                throw new IllegalArgumentException("Invalid quantity for " + in.productName());
            }
            subtotal = subtotal.add(in.unitPrice().multiply(BigDecimal.valueOf(in.quantity())));
        }
        BigDecimal tax = subtotal.multiply(BigDecimal.valueOf(0.18)).setScale(2, RoundingMode.HALF_UP);
        BigDecimal shipping = subtotal.compareTo(BigDecimal.valueOf(5000)) >= 0 ? BigDecimal.ZERO : BigDecimal.valueOf(199.00);
        BigDecimal total = subtotal.add(tax).add(shipping).setScale(2, RoundingMode.HALF_UP);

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
        for (OrderItemInput in : req.items()) {
            OrderItem oi = new OrderItem();
            oi.setOrder(order);
            oi.setProductId(in.productId());
            oi.setProductName(in.productName());
            oi.setProductSku(in.productSku());
            oi.setImageUrl(in.imageUrl());
            oi.setUnitPrice(in.unitPrice());
            oi.setQuantity(in.quantity());
            oi.setLineTotal(in.unitPrice().multiply(BigDecimal.valueOf(in.quantity())).setScale(2, RoundingMode.HALF_UP));
            order.getItems().add(oi);
        }
        order = orderRepo.save(order);

        // Simulated payment
        Payment pay = paymentService.processSimulated(
                order.getId(), order.getOrderNumber(), order.getAuthUserId(),
                order.getTotalAmount(), order.getPaymentMethod(), req.paymentDetails());
        order.setPaymentStatus(pay.getStatus());
        order.setPaymentReference(pay.getTransactionRef());

        if ("FAILED".equalsIgnoreCase(pay.getStatus())) {
            order.setStatus("PAYMENT_FAILED");
            order = orderRepo.save(order);
            notificationRepo.save(new Notification(order.getAuthUserId(), order.getCustomerEmail(),
                    "PAYMENT_FAILED", "Payment Declined: " + order.getOrderNumber(),
                    "Your simulated payment was declined (" + pay.getFailureReason() + ").", order.getOrderNumber()));
            return ResponseEntity.status(HttpStatus.CREATED).body(order);
        }

        // Reserve stock in-process (atomic with @Transactional!)
        for (OrderItemInput in : req.items()) {
            inventoryService.reserve(in.productId(), in.quantity());
        }

        // Create shipment tracking & clear cart
        deliveryService.createShipment(order.getId(), order.getOrderNumber(), order.getAuthUserId(),
                order.getShippingCity(), order.getShippingState());
        cartService.clearCart(order.getAuthUserId());
        notificationRepo.save(new Notification(order.getAuthUserId(), order.getCustomerEmail(),
                "ORDER_PLACED", "Order Confirmed: " + order.getOrderNumber(),
                "Thank you for shopping with NovaCart! Total: ₹" + order.getTotalAmount() + ".", order.getOrderNumber()));

        return ResponseEntity.status(HttpStatus.CREATED).body(orderRepo.save(order));
    }

    @PatchMapping("/{id}/status")
    @Transactional
    public ResponseEntity<Order> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String newStatus = body.getOrDefault("status", "PACKED").toUpperCase();
        String location = body.getOrDefault("location", "NovaExpress Central Hub");
        String note = body.getOrDefault("description", "Order updated to " + newStatus);
        return orderRepo.findById(id).map(order -> {
            order.setStatus(newStatus);
            Order saved = orderRepo.save(order);
            deliveryService.appendStatus(saved.getId(), newStatus, location, note);
            notificationRepo.save(new Notification(saved.getAuthUserId(), saved.getCustomerEmail(),
                    "ORDER_STATUS", "Update on " + saved.getOrderNumber() + ": " + newStatus, note, saved.getOrderNumber()));
            return ResponseEntity.ok(saved);
        }).orElse(ResponseEntity.notFound().build());
    }
}
