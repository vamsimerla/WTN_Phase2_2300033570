package com.novacart.auth.controller;

import com.novacart.auth.entity.AuthUser;
import com.novacart.auth.repository.AuthUserRepository;
import com.novacart.config.JwtService;
import com.novacart.user.entity.UserProfile;
import com.novacart.user.repository.UserProfileRepository;
import io.jsonwebtoken.Claims;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Customer registration, login, JWT validation, and admin user list")
public class AuthController {
    private final AuthUserRepository userRepo;
    private final UserProfileRepository profileRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthController(
            AuthUserRepository userRepo,
            UserProfileRepository profileRepo,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {
        this.userRepo = userRepo;
        this.profileRepo = profileRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public record RegisterRequest(
            @NotBlank @Size(min = 2, max = 120) String fullName,
            @NotBlank @Email String email,
            @NotBlank @Size(min = 6, max = 100) String password
    ) {}
    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {}
    public record UserSummary(Long id, String fullName, String email, String role) {}
    public record AuthResponse(String token, String tokenType, long expiresInMs, UserSummary user) {}
    public record ValidationResponse(boolean valid, Long userId, String email, String fullName, String role) {}

    @PostMapping("/register")
    @Transactional
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest req) {
        String email = req.email().trim().toLowerCase();
        if (userRepo.existsByEmailIgnoreCase(email)) {
            throw new IllegalStateException("An account with this email already exists.");
        }
        AuthUser user = userRepo.save(new AuthUser(
                req.fullName().trim(), email, passwordEncoder.encode(req.password()), "ROLE_CUSTOMER"));
        profileRepo.save(new UserProfile(user.getId(), user.getFullName(), user.getEmail()));
        String token = jwtService.generateToken(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(
                new AuthResponse(token, "Bearer", jwtService.getExpirationMs(),
                        new UserSummary(user.getId(), user.getFullName(), user.getEmail(), user.getRole())));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest req) {
        AuthUser user = userRepo.findByEmailIgnoreCase(req.email().trim())
                .orElseThrow(() -> new SecurityException("Invalid email or password."));
        if (!user.isEnabled() || !passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            throw new SecurityException("Invalid email or password.");
        }
        String token = jwtService.generateToken(user);
        return ResponseEntity.ok(new AuthResponse(token, "Bearer", jwtService.getExpirationMs(),
                new UserSummary(user.getId(), user.getFullName(), user.getEmail(), user.getRole())));
    }

    @GetMapping("/me")
    public UserSummary me(Authentication auth) {
        AuthUser user = userRepo.findByEmailIgnoreCase(auth.getName())
                .orElseThrow(() -> new SecurityException("User not found."));
        return new UserSummary(user.getId(), user.getFullName(), user.getEmail(), user.getRole());
    }

    @GetMapping("/validate")
    public ValidationResponse validate(@RequestHeader(value = "Authorization", required = false) String header) {
        if (header == null || !header.startsWith("Bearer ")) {
            return new ValidationResponse(false, null, null, null, null);
        }
        String token = header.substring(7);
        if (!jwtService.isTokenValid(token)) {
            return new ValidationResponse(false, null, null, null, null);
        }
        Claims c = jwtService.parseClaims(token);
        return new ValidationResponse(true, c.get("userId", Number.class).longValue(),
                c.getSubject(), String.valueOf(c.get("fullName")), String.valueOf(c.get("role")));
    }

    @GetMapping("/admin/users")
    public List<UserSummary> listUsers() {
        return userRepo.findAll().stream()
                .map(u -> new UserSummary(u.getId(), u.getFullName(), u.getEmail(), u.getRole())).toList();
    }
}
