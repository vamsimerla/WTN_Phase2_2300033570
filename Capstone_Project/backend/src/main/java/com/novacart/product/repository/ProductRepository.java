package com.novacart.product.repository;

import com.novacart.product.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {
    List<Product> findByFeaturedTrueAndActiveTrueOrderByCreatedAtDesc();
    List<Product> findByIdIn(List<Long> ids);
    Optional<Product> findBySku(String sku);
}
