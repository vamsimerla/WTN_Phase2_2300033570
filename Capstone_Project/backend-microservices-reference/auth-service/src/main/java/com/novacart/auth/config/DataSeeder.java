package com.novacart.auth.config;

import com.novacart.auth.entity.AuthUser;
import com.novacart.auth.repository.AuthUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);
    private final AuthUserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final String adminPassword;
    private final String customerPassword;

    public DataSeeder(
            AuthUserRepository repository,
            PasswordEncoder passwordEncoder,
            @Value("${novacart.seed.admin-password}") String adminPassword,
            @Value("${novacart.seed.customer-password}") String customerPassword) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.adminPassword = adminPassword;
        this.customerPassword = customerPassword;
    }

    @Override
    public void run(String... args) {
        seedOrFix("NovaCart Administrator", "admin@novacart.local", adminPassword, "ROLE_ADMIN");
        seedOrFix("Vamsi Merla", "vamsi@novacart.local", customerPassword, "ROLE_CUSTOMER");
        seedOrFix("Ananya Rao", "ananya@novacart.local", customerPassword, "ROLE_CUSTOMER");
    }

    private void seedOrFix(String fullName, String email, String rawPassword, String role) {
        repository.findByEmailIgnoreCase(email).ifPresentOrElse(existing -> {
            if (existing.getPasswordHash() == null || existing.getPasswordHash().contains("PLACEHOLDER")) {
                existing.setPasswordHash(passwordEncoder.encode(rawPassword));
                repository.save(existing);
                log.info("Updated BCrypt demo password hash for {}", email);
            }
        }, () -> {
            repository.save(new AuthUser(fullName, email, passwordEncoder.encode(rawPassword), role));
            log.info("Seeded demo account: {} ({})", email, role);
        });
    }
}
