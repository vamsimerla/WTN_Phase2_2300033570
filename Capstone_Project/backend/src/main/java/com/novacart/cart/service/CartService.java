package com.novacart.cart.service;

import com.novacart.cart.entity.Cart;
import com.novacart.cart.entity.CartItem;
import com.novacart.cart.repository.CartRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;

@Service
public class CartService {
    private final CartRepository cartRepo;

    public CartService(CartRepository cartRepo) {
        this.cartRepo = cartRepo;
    }

    public record AddCartItemRequest(Long productId, String productName, String productSku, String imageUrl, BigDecimal unitPrice, Integer quantity) {}

    public Cart getOrCreate(Long userId) {
        return cartRepo.findByAuthUserId(userId).orElseGet(() -> cartRepo.save(new Cart(userId)));
    }

    @Transactional
    public Cart addItem(Long userId, AddCartItemRequest req) {
        int qty = (req.quantity() == null || req.quantity() < 1) ? 1 : req.quantity();
        Cart cart = getOrCreate(userId);
        cart.getItems().stream()
                .filter(i -> i.getProductId().equals(req.productId()))
                .findFirst()
                .ifPresentOrElse(
                        existing -> existing.setQuantity(existing.getQuantity() + qty),
                        () -> {
                            CartItem item = new CartItem();
                            item.setCart(cart);
                            item.setProductId(req.productId());
                            item.setProductName(req.productName());
                            item.setProductSku(req.productSku());
                            item.setImageUrl(req.imageUrl());
                            item.setUnitPrice(req.unitPrice());
                            item.setQuantity(qty);
                            cart.getItems().add(item);
                        });
        cart.setUpdatedAt(Instant.now());
        return cartRepo.save(cart);
    }

    @Transactional
    public Cart updateQuantity(Long userId, Long productId, int qty) {
        Cart cart = getOrCreate(userId);
        if (qty <= 0) {
            cart.getItems().removeIf(i -> i.getProductId().equals(productId));
        } else {
            cart.getItems().stream().filter(i -> i.getProductId().equals(productId)).findFirst()
                    .ifPresent(i -> i.setQuantity(qty));
        }
        cart.setUpdatedAt(Instant.now());
        return cartRepo.save(cart);
    }

    @Transactional
    public Cart removeItem(Long userId, Long productId) {
        Cart cart = getOrCreate(userId);
        cart.getItems().removeIf(i -> i.getProductId().equals(productId));
        cart.setUpdatedAt(Instant.now());
        return cartRepo.save(cart);
    }

    @Transactional
    public Cart clearCart(Long userId) {
        Cart cart = getOrCreate(userId);
        cart.getItems().clear();
        cart.setUpdatedAt(Instant.now());
        return cartRepo.save(cart);
    }
}
