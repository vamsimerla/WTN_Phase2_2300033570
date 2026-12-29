package com.novacart.cart.controller;

import com.novacart.cart.entity.Cart;
import com.novacart.cart.entity.CartItem;
import com.novacart.cart.repository.CartRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
@Tag(name = "Shopping Cart", description = "Persistent per-user shopping cart operations")
public class CartController {
    private final CartRepository cartRepo;

    public CartController(CartRepository cartRepo) {
        this.cartRepo = cartRepo;
    }

    public record AddCartItemRequest(Long productId, String productName, String productSku, String imageUrl, BigDecimal unitPrice, Integer quantity) {}

    @GetMapping("/{userId}")
    @Operation(summary = "Get or create a user's shopping cart")
    public Cart getCart(@PathVariable Long userId) {
        return cartRepo.findByAuthUserId(userId).orElseGet(() -> cartRepo.save(new Cart(userId)));
    }

    @PostMapping("/{userId}/items")
    @Transactional
    @Operation(summary = "Add an item to the cart (or increment quantity)")
    public Cart addItem(@PathVariable Long userId, @RequestBody AddCartItemRequest req) {
        int qty = (req.quantity() == null || req.quantity() < 1) ? 1 : req.quantity();
        Cart cart = cartRepo.findByAuthUserId(userId).orElseGet(() -> cartRepo.save(new Cart(userId)));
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
                        }
                );
        cart.setUpdatedAt(Instant.now());
        return cartRepo.save(cart);
    }

    @PutMapping("/{userId}/items/{productId}")
    @Transactional
    @Operation(summary = "Update item quantity (removes item if <= 0)")
    public Cart updateQuantity(@PathVariable Long userId, @PathVariable Long productId, @RequestBody Map<String, Integer> body) {
        int qty = body.getOrDefault("quantity", 1);
        Cart cart = getCart(userId);
        if (qty <= 0) {
            cart.getItems().removeIf(i -> i.getProductId().equals(productId));
        } else {
            cart.getItems().stream()
                    .filter(i -> i.getProductId().equals(productId))
                    .findFirst()
                    .ifPresent(i -> i.setQuantity(qty));
        }
        cart.setUpdatedAt(Instant.now());
        return cartRepo.save(cart);
    }

    @DeleteMapping("/{userId}/items/{productId}")
    @Transactional
    @Operation(summary = "Remove a product from the cart")
    public Cart removeItem(@PathVariable Long userId, @PathVariable Long productId) {
        Cart cart = getCart(userId);
        cart.getItems().removeIf(i -> i.getProductId().equals(productId));
        cart.setUpdatedAt(Instant.now());
        return cartRepo.save(cart);
    }

    @DeleteMapping("/{userId}")
    @Transactional
    @Operation(summary = "Clear all items from the cart")
    public Cart clearCart(@PathVariable Long userId) {
        Cart cart = getCart(userId);
        cart.getItems().clear();
        cart.setUpdatedAt(Instant.now());
        return cartRepo.save(cart);
    }
}
