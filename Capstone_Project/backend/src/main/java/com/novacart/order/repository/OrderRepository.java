package com.novacart.order.repository;

import com.novacart.order.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByAuthUserIdOrderByCreatedAtDesc(Long authUserId);
    List<Order> findAllByOrderByCreatedAtDesc();
}
