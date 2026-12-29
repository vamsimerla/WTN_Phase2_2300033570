package com.novacart.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

@SpringBootApplication
public class ApiGatewayApplication {
    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }

    @RestController
    @RequestMapping("/fallback")
    static class FallbackController {
        @GetMapping("/{service}")
        public ResponseEntity<Map<String, Object>> fallback(@PathVariable String service) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of(
                    "timestamp", Instant.now().toString(),
                    "status", 503,
                    "error", "Service Unavailable",
                    "message", "The " + service + " is temporarily unavailable. Resilience4j circuit breaker fallback triggered."
            ));
        }

        @GetMapping("/health")
        public Map<String, String> health() {
            return Map.of("status", "UP", "service", "api-gateway");
        }
    }
}
