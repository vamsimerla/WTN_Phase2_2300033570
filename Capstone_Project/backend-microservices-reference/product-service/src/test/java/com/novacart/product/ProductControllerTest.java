package com.novacart.product;

import com.novacart.product.controller.ProductController;
import com.novacart.product.entity.Category;
import com.novacart.product.entity.Product;
import com.novacart.product.entity.ProductReview;
import com.novacart.product.repository.CategoryRepository;
import com.novacart.product.repository.ProductRepository;
import com.novacart.product.repository.ProductReviewRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ProductControllerTest {
    private final ProductRepository productRepo = mock(ProductRepository.class);
    private final CategoryRepository categoryRepo = mock(CategoryRepository.class);
    private final ProductReviewRepository reviewRepo = mock(ProductReviewRepository.class);
    private final ProductController controller = new ProductController(productRepo, categoryRepo, reviewRepo);

    @Test
    void addReviewRecalculatesAverageRating() {
        Product p = new Product();
        p.setId(1L);
        p.setName("Ceramic Pour-Over");
        p.setPrice(BigDecimal.valueOf(5499));
        Category c = new Category();
        c.setId(1L);
        p.setCategory(c);

        ProductReview r1 = new ProductReview();
        r1.setRating(5);
        ProductReview r2 = new ProductReview();
        r2.setRating(4);

        when(productRepo.findById(1L)).thenReturn(Optional.of(p));
        when(reviewRepo.save(any(ProductReview.class))).thenAnswer(inv -> inv.getArgument(0));
        when(reviewRepo.findByProductIdOrderByCreatedAtDesc(1L)).thenReturn(List.of(r1, r2));
        when(productRepo.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        var res = controller.addReview(1L, new ProductController.ReviewRequest(2L, "Vamsi", 4, "Solid", "Really lovely craft."));
        assertEquals(201, res.getStatusCode().value());
        assertEquals(new BigDecimal("4.50"), p.getRatingAvg());
        assertEquals(2, p.getReviewCount());
    }
}
