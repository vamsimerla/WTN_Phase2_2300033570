package com.novacart.product.controller;

import com.novacart.product.entity.Category;
import com.novacart.product.entity.Product;
import com.novacart.product.entity.ProductReview;
import com.novacart.product.repository.CategoryRepository;
import com.novacart.product.repository.ProductRepository;
import com.novacart.product.repository.ProductReviewRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.criteria.Predicate;
import jakarta.validation.constraints.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@RestController
@Tag(name = "Catalog & Reviews", description = "Products, categories, search/filtering, pagination, and customer reviews")
public class ProductController {
    private final ProductRepository productRepo;
    private final CategoryRepository categoryRepo;
    private final ProductReviewRepository reviewRepo;

    public ProductController(ProductRepository productRepo, CategoryRepository categoryRepo, ProductReviewRepository reviewRepo) {
        this.productRepo = productRepo;
        this.categoryRepo = categoryRepo;
        this.reviewRepo = reviewRepo;
    }

    public record ProductRequest(
            @NotBlank String sku,
            @NotBlank String name,
            String slug,
            String shortDescription,
            String description,
            @NotNull @DecimalMin("0.01") BigDecimal price,
            BigDecimal compareAtPrice,
            String imageUrl,
            String galleryUrls,
            @NotNull Long categoryId,
            String brand,
            @NotNull @Min(0) Integer stockQuantity,
            boolean featured,
            boolean active
    ) {}

    public record ReviewRequest(
            @NotNull Long authUserId,
            @NotBlank String reviewerName,
            @NotNull @Min(1) @Max(5) Integer rating,
            String title,
            @NotBlank String comment
    ) {}

    @GetMapping("/api/products")
    @Operation(summary = "Search, filter, sort, and paginate products")
    public Page<Product> listProducts(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Boolean featured,
            @RequestParam(required = false, defaultValue = "true") boolean activeOnly,
            @RequestParam(defaultValue = "newest") String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {

        Sort sortSpec = switch (sort) {
            case "price_asc" -> Sort.by("price").ascending();
            case "price_desc" -> Sort.by("price").descending();
            case "rating" -> Sort.by("ratingAvg").descending();
            case "name" -> Sort.by("name").ascending();
            default -> Sort.by("createdAt").descending();
        };

        Specification<Product> spec = (root, query, cb) -> {
            List<Predicate> preds = new ArrayList<>();
            if (activeOnly) preds.add(cb.isTrue(root.get("active")));
            if (featured != null) preds.add(cb.equal(root.get("featured"), featured));
            if (categoryId != null) preds.add(cb.equal(root.get("category").get("id"), categoryId));
            if (category != null && !category.isBlank() && !category.equalsIgnoreCase("all")) {
                preds.add(cb.equal(cb.lower(root.get("category").get("slug")), category.toLowerCase()));
            }
            if (minPrice != null) preds.add(cb.greaterThanOrEqualTo(root.get("price"), minPrice));
            if (maxPrice != null) preds.add(cb.lessThanOrEqualTo(root.get("price"), maxPrice));
            if (q != null && !q.isBlank()) {
                String like = "%" + q.trim().toLowerCase() + "%";
                preds.add(cb.or(
                        cb.like(cb.lower(root.get("name")), like),
                        cb.like(cb.lower(root.get("shortDescription")), like),
                        cb.like(cb.lower(root.get("brand")), like),
                        cb.like(cb.lower(root.get("sku")), like)
                ));
            }
            return cb.and(preds.toArray(new Predicate[0]));
        };

        return productRepo.findAll(spec, PageRequest.of(page, Math.min(size, 50), sortSpec));
    }

    @GetMapping("/api/products/featured")
    @Operation(summary = "Get featured products for homepage")
    public List<Product> featured() {
        return productRepo.findByFeaturedTrueAndActiveTrueOrderByCreatedAtDesc();
    }

    @GetMapping("/api/products/batch")
    @Operation(summary = "Fetch multiple products by IDs (used by wishlist)")
    public List<Product> batch(@RequestParam List<Long> ids) {
        if (ids == null || ids.isEmpty()) return List.of();
        return productRepo.findByIdIn(ids);
    }

    @GetMapping("/api/products/{id}")
    @Operation(summary = "Get single product details")
    public ResponseEntity<Product> getById(@PathVariable Long id) {
        return productRepo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/api/products")
    @Operation(summary = "Admin: create a new product")
    public ResponseEntity<Product> createProduct(@RequestBody ProductRequest req) {
        Category cat = categoryRepo.findById(req.categoryId())
                .orElseThrow(() -> new NoSuchElementException("Category not found: " + req.categoryId()));
        Product p = new Product();
        applyProductFields(p, req, cat);
        return ResponseEntity.status(HttpStatus.CREATED).body(productRepo.save(p));
    }

    @PutMapping("/api/products/{id}")
    @Operation(summary = "Admin: update an existing product")
    public Product updateProduct(@PathVariable Long id, @RequestBody ProductRequest req) {
        Product p = productRepo.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Product not found: " + id));
        Category cat = categoryRepo.findById(req.categoryId())
                .orElseThrow(() -> new NoSuchElementException("Category not found: " + req.categoryId()));
        applyProductFields(p, req, cat);
        return productRepo.save(p);
    }

    @PatchMapping("/api/products/{id}/stock")
    @Operation(summary = "Sync stock quantity on product record")
    public Product updateStock(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        Product p = productRepo.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Product not found: " + id));
        int qty = body.getOrDefault("stockQuantity", p.getStockQuantity());
        p.setStockQuantity(Math.max(0, qty));
        return productRepo.save(p);
    }

    @DeleteMapping("/api/products/{id}")
    @Operation(summary = "Admin: delete a product")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        if (!productRepo.existsById(id)) return ResponseEntity.notFound().build();
        productRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api/categories")
    @Operation(summary = "List all categories")
    public List<Category> listCategories() {
        return categoryRepo.findAll(Sort.by("name").ascending());
    }

    @PostMapping("/api/categories")
    @Operation(summary = "Admin: create a category")
    public ResponseEntity<Category> createCategory(@RequestBody Category cat) {
        if (cat.getSlug() == null || cat.getSlug().isBlank()) cat.setSlug(slugify(cat.getName()));
        return ResponseEntity.status(HttpStatus.CREATED).body(categoryRepo.save(cat));
    }

    @PutMapping("/api/categories/{id}")
    @Operation(summary = "Admin: update a category")
    public Category updateCategory(@PathVariable Long id, @RequestBody Category req) {
        Category c = categoryRepo.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Category not found: " + id));
        c.setName(req.getName());
        c.setSlug(req.getSlug() == null || req.getSlug().isBlank() ? slugify(req.getName()) : req.getSlug());
        c.setDescription(req.getDescription());
        c.setImageUrl(req.getImageUrl());
        c.setActive(req.isActive());
        return categoryRepo.save(c);
    }

    @DeleteMapping("/api/categories/{id}")
    @Operation(summary = "Admin: delete a category")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        categoryRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api/products/{productId}/reviews")
    @Operation(summary = "List customer reviews for a product")
    public List<ProductReview> getReviews(@PathVariable Long productId) {
        return reviewRepo.findByProductIdOrderByCreatedAtDesc(productId);
    }

    @PostMapping("/api/products/{productId}/reviews")
    @Operation(summary = "Submit a product review and recalculate average rating")
    public ResponseEntity<ProductReview> addReview(@PathVariable Long productId, @RequestBody ReviewRequest req) {
        Product product = productRepo.findById(productId)
                .orElseThrow(() -> new NoSuchElementException("Product not found: " + productId));
        ProductReview review = new ProductReview();
        review.setProductId(productId);
        review.setAuthUserId(req.authUserId());
        review.setReviewerName(req.reviewerName());
        review.setRating(Math.max(1, Math.min(5, req.rating())));
        review.setTitle(req.title());
        review.setComment(req.comment());
        review = reviewRepo.save(review);

        List<ProductReview> all = reviewRepo.findByProductIdOrderByCreatedAtDesc(productId);
        double avg = all.stream().mapToInt(ProductReview::getRating).average().orElse(0.0);
        product.setRatingAvg(BigDecimal.valueOf(avg).setScale(2, RoundingMode.HALF_UP));
        product.setReviewCount(all.size());
        productRepo.save(product);

        return ResponseEntity.status(HttpStatus.CREATED).body(review);
    }

    private void applyProductFields(Product p, ProductRequest req, Category cat) {
        p.setSku(req.sku());
        p.setName(req.name());
        p.setSlug((req.slug() == null || req.slug().isBlank()) ? slugify(req.name()) + "-" + System.currentTimeMillis() % 1000 : req.slug());
        p.setShortDescription(req.shortDescription());
        p.setDescription(req.description());
        p.setPrice(req.price());
        p.setCompareAtPrice(req.compareAtPrice());
        p.setImageUrl(req.imageUrl());
        p.setGalleryUrls(req.galleryUrls());
        p.setCategory(cat);
        p.setBrand(req.brand());
        p.setStockQuantity(req.stockQuantity());
        p.setFeatured(req.featured());
        p.setActive(req.active());
    }

    private String slugify(String input) {
        return input == null ? "item" : input.toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
    }
}
