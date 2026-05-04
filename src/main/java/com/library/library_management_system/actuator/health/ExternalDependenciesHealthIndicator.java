package com.library.library_management_system.actuator.health;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.boot.actuate.health.Status;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class ExternalDependenciesHealthIndicator implements HealthIndicator {

    private final RestTemplate restTemplate;

    private static final String EXTERNAL_API_URL = "https://openlibrary.org/api/books";
    private static final long TIMEOUT_MS = 3000;

    // Кастомный статус DEGRADED
    private static final Status DEGRADED = new Status("DEGRADED");

    @Override
    public Health health() {
        Map<String, Object> details = new HashMap<>();
        int successCount = 0;
        int totalChecks = 0;

        // ISBN API Check
        totalChecks++;
        try {
            Instant start = Instant.now();
            restTemplate.getForEntity(
                    EXTERNAL_API_URL + "?bibkeys=ISBN:0451526538&format=json",
                    String.class
            );
            long responseTime = Duration.between(start, Instant.now()).toMillis();

            details.put("isbnApi", Map.of(
                    "status", "UP",
                    "url", EXTERNAL_API_URL,
                    "responseTime", responseTime + "ms"
            ));
            successCount++;
        } catch (Exception e) {
            log.warn("ISBN API health check failed: {}", e.getMessage());
            details.put("isbnApi", Map.of(
                    "status", "DOWN",
                    "url", EXTERNAL_API_URL,
                    "error", e.getMessage()
            ));
        }

        // Место для других проверок
        // totalChecks++;
        // if (redisHealthy) successCount++;

        details.put("totalChecks", totalChecks);
        details.put("successfulChecks", successCount);
        details.put("message", "External dependencies check completed");

        // Логика определения финального статуса
        if (successCount == totalChecks) {
            return Health.up().withDetails(details).build();
        } else if (successCount > 0) {
            // Частичная работоспособность = DEGRADED
            return Health.status(DEGRADED)
                    .withDetail("warning", "Some external dependencies are unavailable")
                    .withDetails(details)
                    .build();
        } else {
            // Всё упало = DOWN
            return Health.status(DEGRADED)
                    .withDetail("error", "All external dependencies are unavailable")
                    .withDetails(details)
                    .build();
        }
    }
}