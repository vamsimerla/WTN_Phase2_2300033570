package com.novacart.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AuthDtos {
    public record RegisterRequest(
            @NotBlank(message = "Full name is required") @Size(min = 2, max = 120) String fullName,
            @NotBlank(message = "Email is required") @Email(message = "Please enter a valid email") String email,
            @NotBlank(message = "Password is required") @Size(min = 6, max = 100, message = "Password must be at least 6 characters") String password
    ) {}

    public record LoginRequest(
            @NotBlank(message = "Email is required") @Email String email,
            @NotBlank(message = "Password is required") String password
    ) {}

    public record UserSummary(Long id, String fullName, String email, String role) {}

    public record AuthResponse(String token, String tokenType, long expiresInMs, UserSummary user) {}

    public record ValidationResponse(boolean valid, Long userId, String email, String fullName, String role) {}
}
