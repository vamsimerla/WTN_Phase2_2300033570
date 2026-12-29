package com.novacart.auth;

import com.novacart.auth.controller.AuthController;
import com.novacart.auth.dto.AuthDtos.LoginRequest;
import com.novacart.auth.dto.AuthDtos.RegisterRequest;
import com.novacart.auth.entity.AuthUser;
import com.novacart.auth.repository.AuthUserRepository;
import com.novacart.auth.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AuthControllerTest {
    private final AuthUserRepository repo = mock(AuthUserRepository.class);
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private final JwtService jwtService = new JwtService(
            "NovaCartTestSecretKeyMinimum256BitsLongForJjwtValidation2026!", 3600000L);
    private final AuthController controller = new AuthController(repo, encoder, jwtService, "http://localhost:8082");

    @Test
    void registerCreatesCustomerAndReturnsJwt() {
        when(repo.existsByEmailIgnoreCase("new@novacart.local")).thenReturn(false);
        when(repo.save(any(AuthUser.class))).thenAnswer(inv -> {
            AuthUser u = inv.getArgument(0);
            u.setId(42L);
            return u;
        });

        var response = controller.register(new RegisterRequest("Test User", "new@novacart.local", "Secret123"));
        assertEquals(201, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertTrue(jwtService.isTokenValid(response.getBody().token()));
        assertEquals("ROLE_CUSTOMER", response.getBody().user().role());
    }

    @Test
    void loginRejectsWrongPassword() {
        AuthUser user = new AuthUser("Vamsi", "vamsi@novacart.local", encoder.encode("Correct123"), "ROLE_CUSTOMER");
        user.setId(2L);
        when(repo.findByEmailIgnoreCase("vamsi@novacart.local")).thenReturn(Optional.of(user));

        assertThrows(SecurityException.class,
                () -> controller.login(new LoginRequest("vamsi@novacart.local", "Wrong999")));
    }

    @Test
    void registerRejectsDuplicateEmail() {
        when(repo.existsByEmailIgnoreCase("dup@novacart.local")).thenReturn(true);
        assertThrows(IllegalStateException.class,
                () -> controller.register(new RegisterRequest("Dup User", "dup@novacart.local", "Secret123")));
    }
}
