package com.novacart.product.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "product_reviews")
public class ProductReview {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "product_id", nullable = false)
    private Long productId;
    @Column(name = "auth_user_id", nullable = false)
    private Long authUserId;
    @Column(name = "reviewer_name", nullable = false, length = 120)
    private String reviewerName;
    @Column(nullable = false)
    private Integer rating;
    @Column(length = 160)
    private String title;
    @Column(nullable = false, columnDefinition = "TEXT")
    private String comment;
    @Column(name = "verified_purchase", nullable = false)
    private boolean verifiedPurchase = true;
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public ProductReview() {}
    public ProductReview(Long productId, Long authUserId, String reviewerName, int rating, String title, String comment) {
        this.productId = productId; this.authUserId = authUserId; this.reviewerName = reviewerName;
        this.rating = rating; this.title = title; this.comment = comment;
    }

    public Long getId() { return id; }
    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }
    public Long getAuthUserId() { return authUserId; }
    public void setAuthUserId(Long authUserId) { this.authUserId = authUserId; }
    public String getReviewerName() { return reviewerName; }
    public void setReviewerName(String reviewerName) { this.reviewerName = reviewerName; }
    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    public boolean isVerifiedPurchase() { return verifiedPurchase; }
    public Instant getCreatedAt() { return createdAt; }
}
