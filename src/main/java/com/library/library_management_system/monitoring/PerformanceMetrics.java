package com.library.library_management_system.monitoring;

import lombok.Data;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Компонент для сбора метрик производительности
 */
@Component
@Data
public class PerformanceMetrics {

    // Счетчики вызовов методов
    private final Map<String, AtomicLong> methodCallCounts = new ConcurrentHashMap<>();

    // Суммарное время выполнения методов
    private final Map<String, AtomicLong> methodTotalDurations = new ConcurrentHashMap<>();

    // Количество медленных вызовов
    private final Map<String, AtomicLong> slowMethodCounts = new ConcurrentHashMap<>();

    // Количество ошибок
    private final Map<String, AtomicLong> errorCounts = new ConcurrentHashMap<>();

    /**
     * Записать метрику выполнения метода
     */
    public void recordMethodExecution(String methodName, long duration, boolean slow, boolean error) {
        // Увеличиваем счетчик вызовов
        methodCallCounts.computeIfAbsent(methodName, k -> new AtomicLong(0)).incrementAndGet();

        // Добавляем время выполнения
        methodTotalDurations.computeIfAbsent(methodName, k -> new AtomicLong(0)).addAndGet(duration);

        // Увеличиваем счетчик медленных вызовов
        if (slow) {
            slowMethodCounts.computeIfAbsent(methodName, k -> new AtomicLong(0)).incrementAndGet();
        }

        // Увеличиваем счетчик ошибок
        if (error) {
            errorCounts.computeIfAbsent(methodName, k -> new AtomicLong(0)).incrementAndGet();
        }
    }

    /**
     * Получить среднее время выполнения метода
     */
    public double getAverageExecutionTime(String methodName) {
        AtomicLong count = methodCallCounts.get(methodName);
        AtomicLong totalDuration = methodTotalDurations.get(methodName);

        if (count == null || totalDuration == null || count.get() == 0) {
            return 0.0;
        }

        return (double) totalDuration.get() / count.get();
    }

    /**
     * Получить процент медленных вызовов
     */
    public double getSlowCallPercentage(String methodName) {
        AtomicLong count = methodCallCounts.get(methodName);
        AtomicLong slowCount = slowMethodCounts.get(methodName);

        if (count == null || slowCount == null || count.get() == 0) {
            return 0.0;
        }

        return (double) slowCount.get() / count.get() * 100;
    }

    /**
     * Получить процент ошибок
     */
    public double getErrorPercentage(String methodName) {
        AtomicLong count = methodCallCounts.get(methodName);
        AtomicLong errors = errorCounts.get(methodName);

        if (count == null || errors == null || count.get() == 0) {
            return 0.0;
        }

        return (double) errors.get() / count.get() * 100;
    }

    /**
     * Сбросить все метрики
     */
    public void reset() {
        methodCallCounts.clear();
        methodTotalDurations.clear();
        slowMethodCounts.clear();
        errorCounts.clear();
    }
}