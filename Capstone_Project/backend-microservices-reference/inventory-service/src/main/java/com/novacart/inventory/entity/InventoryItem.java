package com.novacart.inventory.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "inventory_items")
public class InventoryItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "product_id", nullable = false, unique = true)
    private Long productId;
    @Column(nullable = false, unique = true, length = 60)
    private String sku;
    @Column(name = "product_name", nullable = false, length = 180)
    private String productName;
    @Column(name = "quantity_available", nullable = false)
    private Integer quantityAvailable = 0;
    @Column(name = "quantity_reserved", nullable = false)
    private Integer quantityReserved = 0;
    @Column(name = "low_stock_threshold", nullable = false)
    private Integer lowStockThreshold = 8;
    @Column(name = "warehouse_location", nullable = false, length = 120)
    private String warehouseLocation = "Hyderabad Fulfillment Hub";
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    @PreUpdate public void onUpdate() { this.updatedAt = Instant.now(); }

    public boolean isLowStock() { return quantityAvailable <= lowStockThreshold; }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }
    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public Integer getQuantityAvailable() { return quantityAvailable; }
    public void setQuantityAvailable(Integer quantityAvailable) { this.quantityAvailable = quantityAvailable; }
    public Integer getQuantityReserved() { return quantityReserved; }
    public void setQuantityReserved(Integer quantityReserved) { this.quantityReserved = quantityReserved; }
    public Integer getLowStockThreshold() { return lowStockThreshold; }
    public void setLowStockThreshold(Integer lowStockThreshold) { this.lowStockThreshold = lowStockThreshold; }
    public String getWarehouseLocation() { return warehouseLocation; }
    public void setWarehouseLocation(String warehouseLocation) { this.warehouseLocation = warehouseLocation; }
    public Instant getUpdatedAt() { return updatedAt; }
}
