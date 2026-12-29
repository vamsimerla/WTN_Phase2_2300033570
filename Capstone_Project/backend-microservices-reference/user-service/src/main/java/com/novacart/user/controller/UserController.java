package com.novacart.user.controller;

import com.novacart.user.entity.Address;
import com.novacart.user.entity.UserProfile;
import com.novacart.user.entity.WishlistItem;
import com.novacart.user.repository.AddressRepository;
import com.novacart.user.repository.UserProfileRepository;
import com.novacart.user.repository.WishlistRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@Tag(name = "Users & Wishlist", description = "Customer profiles, shipping addresses, and wishlist management")
public class UserController {
    private final UserProfileRepository profileRepo;
    private final AddressRepository addressRepo;
    private final WishlistRepository wishlistRepo;

    public UserController(UserProfileRepository profileRepo, AddressRepository addressRepo, WishlistRepository wishlistRepo) {
        this.profileRepo = profileRepo;
        this.addressRepo = addressRepo;
        this.wishlistRepo = wishlistRepo;
    }

    @PostMapping("/api/users/internal/profile")
    public UserProfile createOrUpdateInternal(@RequestBody Map<String, Object> body) {
        Long authUserId = ((Number) body.get("authUserId")).longValue();
        String fullName = String.valueOf(body.get("fullName"));
        String email = String.valueOf(body.get("email"));
        return profileRepo.findByAuthUserId(authUserId)
                .map(p -> {
                    p.setFullName(fullName);
                    p.setEmail(email);
                    return profileRepo.save(p);
                })
                .orElseGet(() -> profileRepo.save(new UserProfile(authUserId, fullName, email)));
    }

    @GetMapping("/api/users/{authUserId}")
    @Operation(summary = "Get customer profile by auth user ID")
    public ResponseEntity<UserProfile> getProfile(@PathVariable Long authUserId) {
        return profileRepo.findByAuthUserId(authUserId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/api/users/{authUserId}")
    @Operation(summary = "Update customer profile details")
    public UserProfile updateProfile(@PathVariable Long authUserId, @RequestBody UserProfile req) {
        UserProfile profile = profileRepo.findByAuthUserId(authUserId)
                .orElseGet(() -> new UserProfile(authUserId, req.getFullName(), req.getEmail()));
        if (req.getFullName() != null) profile.setFullName(req.getFullName());
        if (req.getEmail() != null) profile.setEmail(req.getEmail());
        if (req.getPhone() != null) profile.setPhone(req.getPhone());
        if (req.getBio() != null) profile.setBio(req.getBio());
        return profileRepo.save(profile);
    }

    @GetMapping("/api/addresses/{authUserId}")
    @Operation(summary = "List saved shipping addresses for a user")
    public List<Address> getAddresses(@PathVariable Long authUserId) {
        return addressRepo.findByAuthUserIdOrderByDefaultAddressDescCreatedAtDesc(authUserId);
    }

    @PostMapping("/api/addresses/{authUserId}")
    @Transactional
    @Operation(summary = "Add a new shipping address")
    public ResponseEntity<Address> addAddress(@PathVariable Long authUserId, @RequestBody Address address) {
        address.setAuthUserId(authUserId);
        if (address.isDefaultAddress()) {
            addressRepo.findByAuthUserIdOrderByDefaultAddressDescCreatedAtDesc(authUserId)
                    .forEach(a -> { a.setDefaultAddress(false); addressRepo.save(a); });
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(addressRepo.save(address));
    }

    @DeleteMapping("/api/addresses/{authUserId}/{addressId}")
    public ResponseEntity<Void> deleteAddress(@PathVariable Long authUserId, @PathVariable Long addressId) {
        addressRepo.findById(addressId).ifPresent(a -> {
            if (a.getAuthUserId().equals(authUserId)) addressRepo.delete(a);
        });
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api/wishlist/{authUserId}")
    @Operation(summary = "Get product IDs in customer wishlist")
    public List<WishlistItem> getWishlist(@PathVariable Long authUserId) {
        return wishlistRepo.findByAuthUserIdOrderByCreatedAtDesc(authUserId);
    }

    @PostMapping("/api/wishlist/{authUserId}/{productId}")
    @Operation(summary = "Add product to wishlist")
    public ResponseEntity<WishlistItem> addToWishlist(@PathVariable Long authUserId, @PathVariable Long productId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                wishlistRepo.findByAuthUserIdAndProductId(authUserId, productId)
                        .orElseGet(() -> wishlistRepo.save(new WishlistItem(authUserId, productId)))
        );
    }

    @DeleteMapping("/api/wishlist/{authUserId}/{productId}")
    @Transactional
    @Operation(summary = "Remove product from wishlist")
    public ResponseEntity<Void> removeFromWishlist(@PathVariable Long authUserId, @PathVariable Long productId) {
        wishlistRepo.deleteByAuthUserIdAndProductId(authUserId, productId);
        return ResponseEntity.noContent().build();
    }
}
