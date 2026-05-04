package com.library.library_management_system.actuator.health;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

import java.io.File;
import java.nio.file.FileStore;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
public class DiskSpaceHealthIndicator implements HealthIndicator {

    private static final long MIN_FREE_SPACE_GB = 1; // 1 GB минимум
    private static final String LOG_DIRECTORY = "./logs";

    @Override
    public Health health() {
        Map<String, Object> details = new HashMap<>();

        try {
            File logDir = new File(LOG_DIRECTORY);
            if (!logDir.exists()) {
                logDir.mkdirs();
            }

            FileStore store = Files.getFileStore(Paths.get(LOG_DIRECTORY));

            long usableSpace = store.getUsableSpace();
            long totalSpace = store.getTotalSpace();
            long usedSpace = totalSpace - usableSpace;

            long usableSpaceGB = usableSpace / (1024 * 1024 * 1024);
            long totalSpaceGB = totalSpace / (1024 * 1024 * 1024);
            long usedSpaceGB = usedSpace / (1024 * 1024 * 1024);

            double usagePercent = (double) usedSpace / totalSpace * 100;

            details.put("path", LOG_DIRECTORY);
            details.put("total", totalSpaceGB + " GB");
            details.put("used", usedSpaceGB + " GB");
            details.put("free", usableSpaceGB + " GB");
            details.put("usagePercent", String.format("%.2f%%", usagePercent));
            details.put("threshold", MIN_FREE_SPACE_GB + " GB");

            if (usableSpaceGB < MIN_FREE_SPACE_GB) {
                details.put("error", "Insufficient disk space for logs");
                log.error("Disk space critical: only {}GB available", usableSpaceGB);
                return Health.down()
                        .withDetails(details)
                        .build();
            }

            if (usagePercent > 90) {
                details.put("warning", "Disk usage is high");
                log.warn("Disk usage high: {}", String.format("%.2f%%", usagePercent));
            }

            return Health.up()
                    .withDetails(details)
                    .build();

        } catch (Exception e) {
            log.error("Disk space health check failed", e);
            return Health.down()
                    .withException(e)
                    .build();
        }
    }
}
