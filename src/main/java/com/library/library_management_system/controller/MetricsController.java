package com.library.library_management_system.controller;

import com.library.library_management_system.monitoring.PerformanceMetrics;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Контроллер для просмотра метрик производительности
 */
@RestController
@RequestMapping("/api/metrics")
@RequiredArgsConstructor
public class MetricsController {

    private final PerformanceMetrics performanceMetrics;

    /**
     * Получить все метрики производительности
     */
    @GetMapping("/performance")
    public Map<String, Map<String, Object>> getPerformanceMetrics() {
        Map<String, Map<String, Object>> result = new HashMap<>();

        performanceMetrics.getMethodCallCounts().forEach((method, count) -> {
            Map<String, Object> metrics = new HashMap<>();
            metrics.put("totalCalls", count.get());
            metrics.put("averageTime", String.format("%.2f ms",
                    performanceMetrics.getAverageExecutionTime(method)));
            metrics.put("slowCallPercentage", String.format("%.2f%%",
                    performanceMetrics.getSlowCallPercentage(method)));
            metrics.put("errorPercentage", String.format("%.2f%%",
                    performanceMetrics.getErrorPercentage(method)));

            result.put(method, metrics);
        });

        return result;
    }

    /**
     * Сбросить все метрики
     */
    @PostMapping("/performance/reset")
    public Map<String, String> resetMetrics() {
        performanceMetrics.reset();
        return Map.of("status", "Метрики успешно сброшены");
    }
}