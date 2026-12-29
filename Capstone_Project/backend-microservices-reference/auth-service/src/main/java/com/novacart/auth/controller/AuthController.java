package com.novacart.auth.controller;

import com.novacart.auth.dto.AuthDtos.*;
import com.novacart.auth.entity.AuthUser;
import com.novacart.auth.repository.AuthUserRepository;
import com.novacart.auth.security.JwtService;
import io.jsonwebtoken.Claims;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Registration, JWT login, token validation, and role access")
public class AuthController {
    private static final Logger log = LoggerFactory.getLogger(AuthController.class);
    private final AuthUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final String userServiceUrl;

    public AuthController(
            AuthUserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            @Value("${novacart.user-service-url:http://localhost:8082}") String userServiceUrl) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.userServiceUrl = userServiceUrl;
    }

    @PostMapping("/register")
    @Operation(summary = "Register a new customer account")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest req) {
        if (userRepository.existsByEmailIgnoreCase(req.email().trim())) {
            throw new IllegalStateException("An account with this email already exists.");
        }
        AuthUser user = new AuthUser(
                req.fullName().trim(),
                req.email().trim().toLowerCase(),
                passwordEncoder.encode(req.password()),
                "ROLE_CUSTOMER"
        );
        user = userRepository.save(user);
        syncUserProfileQuietly(user);
        String token = jwtService.generateToken(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(
                new AuthResponse(token, "Bearer", jwtService.getExpirationMs(),
                        new UserSummary(user.getId(), user.getFullName(), user.getEmail(), user.getRole()))
        );
    }

    @PostMapping("/login")
    @Operation(summary = "Authenticate and receive a JWT token")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest req) {
        AuthUser user = userRepository.findByEmailIgnoreCase(req.email().trim())
                .orElseThrow(() -> new SecurityException("Invalid email or password."));
        if (!user.isEnabled() || !passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            throw new SecurityException("Invalid email or password.");
        }
        String token = jwtService.generateToken(user);
        return ResponseEntity.ok(
                new AuthResponse(token, "Bearer", jwtService.getExpirationMs(),
                        new UserSummary(user.getId(), user.getFullName(), user.getEmail(), user.getRole()))
        );
    }

    @GetMapping("/me")
    @Operation(summary = "Get current authenticated user")
    public ResponseEntity<UserSummary> me(Authentication authentication) {
        AuthUser user = userRepository.findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new SecurityException("User not found."));
        return ResponseEntity.ok(new UserSummary(user.getId(), user.getFullName(), user.getEmail(), user.getRole()));
    }

    @GetMapping("/validate")
    @Operation(summary = "Validate a JWT Bearer token")
    public ResponseEntity<ValidationResponse> validate(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.ok(new ValidationResponse(false, null, null, null, null));
        }
        String token = authHeader.substring(7);
        if (!jwtService.isTokenValid(token)) {
            return ResponseEntity.ok(new ValidationResponse(false, null, null, null, null));
        }
        Claims claims = jwtService.parseClaims(token);
        Long userId = claims.get("userId", Number.class).longValue();
        return ResponseEntity.ok(new ValidationResponse(
                true, userId, claims.getSubject(), String.valueOf(claims.get("fullName")), String.valueOf(claims.get("role"))));
    }

    @GetMapping("/admin/users")
    @Operation(summary = "Admin: list all registered accounts")
    public List<UserSummary> listUsers() {
        return userRepository.findAll().stream()
                .map(u -> new UserSummary(u.getId(), u.getFullName(), u.getEmail(), u.getRole()))
                .toList();
    }

    private void syncUserProfileQuietly(AuthUser user) {
        try {
            RestClient.create().post()
                    .uri(userServiceUrl + "/api/users/internal/profile")
                    .body(Map.of(
                            "authUserId", user.getId(),
                            "fullName", user.getFullName(),
                            "email", user.getEmail()
                    ))
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception ex) {
            log.warn("Could not sync profile to user-service for {}: {}", user.getEmail(), ex.getMessage());
        }
    }
}
