package com.novacart.inventory.controller;

import com.novacart.inventory.entity.InventoryItem;
import com.novacart.inventory.repository.InventoryRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/inventory")
@Tag(name = "Inventory", description = "Stock tracking, reservations, restocking, and low-stock monitoring")
public class InventoryController {
    private static final Logger log = LoggerFactory.getLogger(InventoryController.class);
    private final InventoryRepository repo;
    private final String productServiceUrl;

    public InventoryController(
            InventoryRepository repo,
            @Value("${novacart.product-service-url:http://localhost:8083}") String productServiceUrl) {
        this.repo = repo;
        this.productServiceUrl = productServiceUrl;
    }

    @GetMapping
    @Operation(summary = "List all inventory items")
    public List<InventoryItem> listAll() {
        return repo.findAll();
    }

    @GetMapping("/low-stock")
    @Operation(summary = "List items at or below low-stock threshold")
    public List<InventoryItem> lowStock() {
        return repo.findAll().stream().filter(InventoryItem::isLowStock).toList();
    }

    @GetMapping("/{productId}")
    @Operation(summary = "Get inventory level for a product")
    public ResponseEntity<InventoryItem> getByProduct(@PathVariable Long productId) {
        return repo.findByProductId(productId).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{productId}")
    @Operation(summary = "Admin: update stock quantity and threshold")
    public InventoryItem updateStock(@PathVariable Long productId, @RequestBody Map<String, Object> body) {
        InventoryItem item = repo.findByProductId(productId).orElseGet(() -> {
            InventoryItem ni = new InventoryItem();
            ni.setProductId(productId);
            ni.setSku(String.valueOf(body.getOrDefault("sku", "NC-" + productId)));
            ni.setProductName(String.valueOf(body.getOrDefault("productName", "Product " + productId)));
            return ni;
        });
        if (body.containsKey("quantityAvailable")) {
            item.setQuantityAvailable(Math.max(0, ((Number) body.get("quantityAvailable")).intValue()));
        }
        if (body.containsKey("lowStockThreshold")) {
            item.setLowStockThreshold(Math.max(1, ((Number) body.get("lowStockThreshold")).intValue()));
        }
        if (body.containsKey("warehouseLocation")) {
            item.setWarehouseLocation(String.valueOf(body.get("warehouseLocation")));
        }
        item = repo.save(item);
        syncProductStockQuietly(productId, item.getQuantityAvailable());
        return item;
    }

    @PostMapping("/{productId}/reserve")
    @Operation(summary = "Reserve stock during order placement")
    public ResponseEntity<Map<String, Object>> reserve(@PathVariable Long productId, @RequestBody Map<String, Integer> body) {
        int qty = body.getOrDefault("quantity", 1);
        if (qty <= 0) return ResponseEntity.badRequest().body(Map.of("message", "Quantity must be positive"));
        InventoryItem item = repo.findByProductId(productId)
                .orElseThrow(() -> new NoSuchElementException("Inventory item not found for product " + productId));
        if (item.getQuantityAvailable() < qty) {
            return ResponseEntity.status(409).body(Map.of(
                    "reserved", false,
                    "productId", productId,
                    "available", item.getQuantityAvailable(),
                    "message", "Insufficient stock for " + item.getProductName()
            ));
        }
        item.setQuantityAvailable(item.getQuantityAvailable() - qty);
        item.setQuantityReserved(item.getQuantityReserved() + qty);
        repo.save(item);
        syncProductStockQuietly(productId, item.getQuantityAvailable());
        return ResponseEntity.ok(Map.of("reserved", true, "productId", productId, "remaining", item.getQuantityAvailable()));
    }

    @KafkaListener(topics = "order-placed-events", groupId = "inventory-service-group")
    public void onOrderPlaced(String payload) {
        log.info("[Kafka Consumer] InventoryService received order-placed event: {}", payload);
    }

    private void syncProductStockQuietly(Long productId, int available) {
        try {
            RestClient.create().patch()
                    .uri(productServiceUrl + "/api/products/" + productId + "/stock")
                    .body(Map.of("stockQuantity", available))
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception ex) {
            log.warn("Could not sync stock to product-service for product {}: {}", productId, ex.getMessage());
        }
    }
}
