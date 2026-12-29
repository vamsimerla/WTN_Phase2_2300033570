package com.novacart.product.repository;

import com.novacart.product.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {
    List<Product> findByFeaturedTrueAndActiveTrueOrderByCreatedAtDesc();
    Optional<Product> findBySlug(String slug);
    List<Product> findByIdIn(List<Long> ids);
}
