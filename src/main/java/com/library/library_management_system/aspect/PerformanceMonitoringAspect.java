package com.library.library_management_system.aspect;

import com.library.library_management_system.annotation.MonitorPerformance;
import com.library.library_management_system.config.LoggerConstants;
import com.library.library_management_system.monitoring.PerformanceMetrics;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

/**
 * Аспект для мониторинга производительности методов с аннотацией @MonitorPerformance
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class PerformanceMonitoringAspect {

    private static final Logger performanceLogger =
            LoggerFactory.getLogger(LoggerConstants.PERFORMANCE_LOGGER);

    private final PerformanceMetrics performanceMetrics;

    /**
     * Мониторинг производительности методов с аннотацией @MonitorPerformance
     */
    @Around("@annotation(com.library.library_management_system.annotation.MonitorPerformance)")
    public Object monitorPerformance(ProceedingJoinPoint joinPoint) throws Throwable {

        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        MonitorPerformance annotation = method.getAnnotation(MonitorPerformance.class);

        String methodName = signature.toShortString();
        String operation = annotation.operation().isEmpty()
                ? methodName
                : annotation.operation();
        long threshold = annotation.thresholdMs();
        boolean critical = annotation.critical();

        long startTime = System.currentTimeMillis();
        Object result = null;
        Throwable exception = null;

        try {
            result = joinPoint.proceed();
            return result;
        } catch (Throwable ex) {
            exception = ex;
            throw ex;
        } finally {
            long duration = System.currentTimeMillis() - startTime;
            boolean slow = duration > threshold;
            boolean error = exception != null;
            logPerformance(operation, methodName, duration, threshold, critical, exception);

            performanceMetrics.recordMethodExecution(operation, duration, slow, error);

            logPerformance(operation, methodName, duration, threshold, critical, exception);
        }
    }

    /**
     * Логирование производительности операции
     */
    private void logPerformance(String operation, String methodName, long duration,
                                long threshold, boolean critical, Throwable exception) {

        String status = exception != null ? "FAILED" : "SUCCESS";
        String criticalMarker = critical ? "[CRITICAL]" : "";

        if (exception != null) {
            // Ошибка при выполнении
            performanceLogger.error("PERFORMANCE {} {} | Operation: {} | Method: {} | Duration: {}ms | Status: {} | Error: {}",
                    criticalMarker, "ERROR", operation, methodName, duration, status, exception.getMessage());

        } else if (duration > threshold) {
            // Превышен порог времени выполнения
            performanceLogger.warn("PERFORMANCE {} SLOW | Operation: {} | Method: {} | Duration: {}ms | Threshold: {}ms | Status: {}",
                    criticalMarker, operation, methodName, duration, threshold, status);

        } else if (critical) {
            // Критичная операция выполнена успешно
            performanceLogger.info("PERFORMANCE {} | Operation: {} | Method: {} | Duration: {}ms | Status: {}",
                    criticalMarker, operation, methodName, duration, status);

        } else {
            // Обычная операция
            performanceLogger.debug("PERFORMANCE | Operation: {} | Method: {} | Duration: {}ms | Status: {}",
                    operation, methodName, duration, status);
        }
    }
}