package com.library.library_management_system.actuator.health;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
@Profile("prod")
public class DatabaseHealthIndicator implements HealthIndicator {

    private final JdbcTemplate jdbcTemplate;

    private static final String TEST_QUERY = "SELECT COUNT(*) FROM books WHERE id > 0";
    private static final long WARNING_THRESHOLD_MS = 100;
    private static final long ERROR_THRESHOLD_MS = 500;

    @Override
    public Health health() {
        Map<String, Object> details = new HashMap<>();

        try {
            Instant start = Instant.now();

            // Выполняем тестовый запрос
            Integer count = jdbcTemplate.queryForObject(TEST_QUERY, Integer.class);

            long responseTime = Duration.between(start, Instant.now()).toMillis();

            details.put("database", "PostgreSQL");
            details.put("responseTime", responseTime + "ms");
            details.put("booksCount", count);
            details.put("query", TEST_QUERY);

            // Определяем статус на основе времени отклика
            if (responseTime > ERROR_THRESHOLD_MS) {
                details.put("warning", "Database response time is critically high");
                log.warn("Database health check: response time {}ms exceeds error threshold", responseTime);
                return Health.down()
                        .withDetails(details)
                        .build();
            } else if (responseTime > WARNING_THRESHOLD_MS) {
                details.put("warning", "Database response time is elevated");
                log.warn("Database health check: response time {}ms exceeds warning threshold", responseTime);
                return Health.up()
                        .withDetails(details)
                        .build();
            }

            return Health.up()
                    .withDetails(details)
                    .build();

        } catch (Exception e) {
            log.error("Database health check failed", e);
            return Health.down()
                    .withException(e)
                    .withDetails(details)
                    .build();
        }
    }
}