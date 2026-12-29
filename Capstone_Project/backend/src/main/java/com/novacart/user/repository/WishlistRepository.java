package com.novacart.user.repository;

import com.novacart.user.entity.WishlistItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface WishlistRepository extends JpaRepository<WishlistItem, Long> {
    List<WishlistItem> findByAuthUserIdOrderByCreatedAtDesc(Long authUserId);
    Optional<WishlistItem> findByAuthUserIdAndProductId(Long authUserId, Long productId);
    void deleteByAuthUserIdAndProductId(Long authUserId, Long productId);
}
