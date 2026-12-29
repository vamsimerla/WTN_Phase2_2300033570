package com.novacart.user.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "wishlist_items", uniqueConstraints = @UniqueConstraint(columnNames = {"auth_user_id", "product_id"}))
public class WishlistItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "auth_user_id", nullable = false)
    private Long authUserId;
    @Column(name = "product_id", nullable = false)
    private Long productId;
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public WishlistItem() {}
    public WishlistItem(Long authUserId, Long productId) {
        this.authUserId = authUserId;
        this.productId = productId;
    }

    public Long getId() { return id; }
    public Long getAuthUserId() { return authUserId; }
    public Long getProductId() { return productId; }
    public Instant getCreatedAt() { return createdAt; }
}
