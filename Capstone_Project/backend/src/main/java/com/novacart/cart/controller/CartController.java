package com.novacart.cart.controller;

import com.novacart.cart.entity.Cart;
import com.novacart.cart.service.CartService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/cart")
@Tag(name = "Shopping Cart", description = "Persistent per-user shopping cart")
public class CartController {
    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping("/{userId}") public Cart getCart(@PathVariable Long userId) { return cartService.getOrCreate(userId); }
    @PostMapping("/{userId}/items")
    public Cart addItem(@PathVariable Long userId, @RequestBody CartService.AddCartItemRequest req) {
        return cartService.addItem(userId, req);
    }
    @PutMapping("/{userId}/items/{productId}")
    public Cart updateQty(@PathVariable Long userId, @PathVariable Long productId, @RequestBody Map<String, Integer> body) {
        return cartService.updateQuantity(userId, productId, body.getOrDefault("quantity", 1));
    }
    @DeleteMapping("/{userId}/items/{productId}")
    public Cart removeItem(@PathVariable Long userId, @PathVariable Long productId) {
        return cartService.removeItem(userId, productId);
    }
    @DeleteMapping("/{userId}")
    public Cart clear(@PathVariable Long userId) { return cartService.clearCart(userId); }
}
