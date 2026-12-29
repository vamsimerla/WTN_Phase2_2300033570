package com.novacart.user.controller;

import com.novacart.user.entity.Address;
import com.novacart.user.entity.UserProfile;
import com.novacart.user.entity.WishlistItem;
import com.novacart.user.repository.AddressRepository;
import com.novacart.user.repository.UserProfileRepository;
import com.novacart.user.repository.WishlistRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Tag(name = "Users & Wishlist", description = "Customer profile, saved addresses, and wishlist")
public class UserController {
    private final UserProfileRepository profileRepo;
    private final AddressRepository addressRepo;
    private final WishlistRepository wishlistRepo;

    public UserController(UserProfileRepository profileRepo, AddressRepository addressRepo, WishlistRepository wishlistRepo) {
        this.profileRepo = profileRepo;
        this.addressRepo = addressRepo;
        this.wishlistRepo = wishlistRepo;
    }

    @GetMapping("/api/users/{authUserId}")
    public ResponseEntity<UserProfile> getProfile(@PathVariable Long authUserId) {
        return profileRepo.findByAuthUserId(authUserId).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/api/users/{authUserId}")
    public UserProfile updateProfile(@PathVariable Long authUserId, @RequestBody UserProfile req) {
        UserProfile p = profileRepo.findByAuthUserId(authUserId)
                .orElseGet(() -> new UserProfile(authUserId, req.getFullName(), req.getEmail()));
        if (req.getFullName() != null) p.setFullName(req.getFullName());
        if (req.getPhone() != null) p.setPhone(req.getPhone());
        if (req.getBio() != null) p.setBio(req.getBio());
        return profileRepo.save(p);
    }

    @GetMapping("/api/addresses/{authUserId}")
    public List<Address> getAddresses(@PathVariable Long authUserId) {
        return addressRepo.findByAuthUserIdOrderByDefaultAddressDescCreatedAtDesc(authUserId);
    }

    @PostMapping("/api/addresses/{authUserId}")
    @Transactional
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
    public List<WishlistItem> getWishlist(@PathVariable Long authUserId) {
        return wishlistRepo.findByAuthUserIdOrderByCreatedAtDesc(authUserId);
    }

    @PostMapping("/api/wishlist/{authUserId}/{productId}")
    public ResponseEntity<WishlistItem> addToWishlist(@PathVariable Long authUserId, @PathVariable Long productId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                wishlistRepo.findByAuthUserIdAndProductId(authUserId, productId)
                        .orElseGet(() -> wishlistRepo.save(new WishlistItem(authUserId, productId))));
    }

    @DeleteMapping("/api/wishlist/{authUserId}/{productId}")
    @Transactional
    public ResponseEntity<Void> removeFromWishlist(@PathVariable Long authUserId, @PathVariable Long productId) {
        wishlistRepo.deleteByAuthUserIdAndProductId(authUserId, productId);
        return ResponseEntity.noContent().build();
    }
}
