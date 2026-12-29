package com.novacart.inventory.controller;

import com.novacart.inventory.entity.InventoryItem;
import com.novacart.inventory.repository.InventoryRepository;
import com.novacart.inventory.service.InventoryService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/inventory")
@Tag(name = "Inventory", description = "Stock tracking, reservations, and low-stock monitoring")
public class InventoryController {
    private final InventoryService service;
    private final InventoryRepository repo;

    public InventoryController(InventoryService service, InventoryRepository repo) {
        this.service = service;
        this.repo = repo;
    }

    @GetMapping public List<InventoryItem> listAll() { return service.listAll(); }
    @GetMapping("/low-stock") public List<InventoryItem> lowStock() { return service.lowStock(); }
    @GetMapping("/{productId}")
    public ResponseEntity<InventoryItem> byProduct(@PathVariable Long productId) {
        return repo.findByProductId(productId).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
    @PutMapping("/{productId}")
    public InventoryItem update(@PathVariable Long productId, @RequestBody Map<String, Object> body) {
        return service.updateStock(productId, body);
    }
}
