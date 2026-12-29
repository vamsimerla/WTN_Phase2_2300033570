package com.novacart.inventory.service;

import com.novacart.inventory.entity.InventoryItem;
import com.novacart.inventory.repository.InventoryRepository;
import com.novacart.product.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@Service
public class InventoryService {
    private final InventoryRepository repo;
    private final ProductRepository productRepo;

    public InventoryService(InventoryRepository repo, ProductRepository productRepo) {
        this.repo = repo;
        this.productRepo = productRepo;
    }

    public List<InventoryItem> listAll() { return repo.findAll(); }

    public List<InventoryItem> lowStock() {
        return repo.findAll().stream().filter(InventoryItem::isLowStock).toList();
    }

    @Transactional
    public InventoryItem updateStock(Long productId, Map<String, Object> body) {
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
        InventoryItem saved = repo.save(item);
        productRepo.findById(productId).ifPresent(p -> {
            p.setStockQuantity(saved.getQuantityAvailable());
            productRepo.save(p);
        });
        return saved;
    }

    @Transactional
    public InventoryItem reserve(Long productId, int qty) {
        if (qty <= 0) throw new IllegalArgumentException("Quantity must be greater than zero.");
        InventoryItem item = repo.findByProductId(productId)
                .orElseThrow(() -> new NoSuchElementException("Inventory record not found for product " + productId));
        if (item.getQuantityAvailable() < qty) {
            throw new IllegalStateException("Insufficient stock for " + item.getProductName()
                    + " (available: " + item.getQuantityAvailable() + ").");
        }
        item.setQuantityAvailable(item.getQuantityAvailable() - qty);
        item.setQuantityReserved(item.getQuantityReserved() + qty);
        InventoryItem saved = repo.save(item);
        productRepo.findById(productId).ifPresent(p -> {
            p.setStockQuantity(saved.getQuantityAvailable());
            productRepo.save(p);
        });
        return saved;
    }
}
