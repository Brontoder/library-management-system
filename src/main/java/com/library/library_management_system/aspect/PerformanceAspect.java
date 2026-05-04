package com.library.library_management_system.aspect;

import com.library.library_management_system.config.LoggerConstants;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Аспект для базового мониторинга производительности всех методов сервисов и репозиториев.
 * Автоматически измеряет время выполнения и предупреждает о медленных операциях.
 */
@Slf4j
@Aspect
@Component
public class PerformanceAspect {

    private static final Logger performanceLogger =
            LoggerFactory.getLogger(LoggerConstants.PERFORMANCE_LOGGER);

    // Пороги времени выполнения (в миллисекундах)
    // Если метод выполняется дольше порога, выдается предупреждение
    private static final long SERVICE_SLOW_THRESHOLD = 1000;    // 1 секунда для сервисов
    private static final long SERVICE_WARN_THRESHOLD = 100;     // 100ms для логирования
    private static final long REPOSITORY_SLOW_THRESHOLD = 500;  // 0.5 секунды для репозиториев
    private static final long REPOSITORY_WARN_THRESHOLD = 200;  // 200ms для предупреждений о медленных запросах

    /**
     * Pointcut для всех публичных методов в сервисах.
     * Перехватывает все публичные методы в пакете service и его подпакетах.
     */
    @Pointcut("execution(public * com.library.library_management_system.service..*(..))")
    public void publicServiceMethods() {}

    /**
     * Pointcut для всех методов репозиториев.
     * Перехватывает все методы (включая унаследованные от JpaRepository).
     */
    @Pointcut("execution(* com.library.library_management_system.repository..*(..))")
    public void repositoryMethods() {}

    /**
     * Pointcut для всех методов в сервисах (альтернативный подход через within).
     * Используется для более широкого охвата всех методов класса.
     */
    @Pointcut("within(com.library.library_management_system.service..*)")
    public void serviceMethods() {}

    /**
     * Мониторинг производительности публичных методов сервисов.
     * Измеряет время выполнения и логирует предупреждения для медленных операций.
     *
     * @param joinPoint точка выполнения метода
     * @return результат выполнения метода
     * @throws Throwable если метод выбросил исключение
     */
    @Around("publicServiceMethods()")
    public Object monitorServicePerformance(ProceedingJoinPoint joinPoint) throws Throwable {
        return monitorMethodPerformance(
                joinPoint,
                "SERVICE",
                SERVICE_SLOW_THRESHOLD,
                SERVICE_WARN_THRESHOLD
        );
    }

    /**
     * Мониторинг производительности методов репозиториев (запросов к БД).
     * Измеряет время выполнения запросов и подсчитывает количество возвращенных записей.
     * Предупреждает о медленных запросах, которые могут указывать на необходимость оптимизации.
     *
     * @param joinPoint точка выполнения метода
     * @return результат выполнения метода
     * @throws Throwable если метод выбросил исключение
     */
    @Around("repositoryMethods()")
    public Object monitorRepositoryPerformance(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().toShortString();
        long startTime = System.currentTimeMillis();

        try {
            Object result = joinPoint.proceed();
            long duration = System.currentTimeMillis() - startTime;

            // Подсчёт количества результатов (количество строк в результате запроса)
            // Помогает выявлять запросы, возвращающие слишком много данных
            int rowCount = 0;
            if (result instanceof Iterable) {
                for (Object ignored : (Iterable<?>) result) {
                    rowCount++;
                }
            }

            logRepositoryPerformance(methodName, duration, rowCount, null);

            return result;

        } catch (Throwable ex) {
            long duration = System.currentTimeMillis() - startTime;
            logRepositoryPerformance(methodName, duration, 0, ex);
            throw ex;
        }
    }

    /**
     * Универсальный метод для мониторинга производительности.
     * Используется для измерения времени выполнения методов сервисов.
     *
     * @param joinPoint точка выполнения метода
     * @param operationType тип операции (SERVICE, DB_QUERY и т.д.)
     * @param slowThreshold порог для определения медленной операции (в мс)
     * @param warnThreshold порог для логирования предупреждения (в мс)
     * @return результат выполнения метода
     * @throws Throwable если метод выбросил исключение
     */
    private Object monitorMethodPerformance(ProceedingJoinPoint joinPoint,
                                            String operationType,
                                            long slowThreshold,
                                            long warnThreshold) throws Throwable {

        String methodName = joinPoint.getSignature().toShortString();
        long startTime = System.currentTimeMillis();

        try {
            Object result = joinPoint.proceed();
            long duration = System.currentTimeMillis() - startTime;

            logPerformance(operationType, methodName, duration, slowThreshold, warnThreshold, null);

            return result;

        } catch (Throwable ex) {
            long duration = System.currentTimeMillis() - startTime;
            logPerformance(operationType, methodName, duration, slowThreshold, warnThreshold, ex);
            throw ex;
        }
    }

    /**
     * Логирование производительности методов сервисов.
     * Использует разные уровни логирования в зависимости от времени выполнения:
     * - ERROR: если произошла ошибка
     * - WARN: если время превысило порог медленной операции
     * - INFO: если время превысило порог предупреждения
     * - DEBUG: для остальных случаев
     *
     * @param operationType тип операции
     * @param methodName имя метода
     * @param duration время выполнения в миллисекундах
     * @param slowThreshold порог медленной операции
     * @param warnThreshold порог предупреждения
     * @param exception исключение, если произошла ошибка
     */
    private void logPerformance(String operationType, String methodName,
                                long duration, long slowThreshold,
                                long warnThreshold, Throwable exception) {

        if (exception != null) {
            // Ошибка при выполнении операции
            performanceLogger.error("ERROR_{} | Method: {} | Duration: {}ms | Error: {}",
                    operationType, methodName, duration, exception.getMessage());

        } else if (duration > slowThreshold) {
            // Операция выполнялась дольше порога медленной операции
            performanceLogger.warn("SLOW_{} | Method: {} | Duration: {}ms | Threshold: {}ms",
                    operationType, methodName, duration, slowThreshold);

        } else if (duration > warnThreshold) {
            // Операция заняла больше времени, чем ожидалось (но меньше порога медленной)
            performanceLogger.info("{} | Method: {} | Duration: {}ms",
                    operationType, methodName, duration);

        } else {
            // Нормальное выполнение операции
            performanceLogger.debug("{} | Method: {} | Duration: {}ms",
                    operationType, methodName, duration);
        }
    }

    /**
     * Специализированное логирование производительности запросов к БД.
     * Дополнительно включает информацию о количестве возвращенных записей.
     *
     * @param methodName имя метода репозитория
     * @param duration время выполнения запроса в миллисекундах
     * @param rowCount количество возвращенных записей
     * @param exception исключение, если произошла ошибка
     */
    private void logRepositoryPerformance(String methodName, long duration,
                                          int rowCount, Throwable exception) {

        if (exception != null) {
            // Ошибка при выполнении запроса к БД
            performanceLogger.error("ERROR_QUERY | Method: {} | Duration: {}ms | Error: {}",
                    methodName, duration, exception.getMessage());

        } else if (duration > REPOSITORY_SLOW_THRESHOLD) {
            // Медленный запрос - может потребоваться оптимизация или добавление индексов
            performanceLogger.warn("SLOW_QUERY | Method: {} | Duration: {}ms | Rows: {} | Threshold: {}ms",
                    methodName, duration, rowCount, REPOSITORY_SLOW_THRESHOLD);

        } else if (duration > REPOSITORY_WARN_THRESHOLD) {
            // Запрос занял больше времени, чем обычно
            performanceLogger.info("DB_QUERY | Method: {} | Duration: {}ms | Rows: {}",
                    methodName, duration, rowCount);

        } else {
            // Быстрый запрос
            performanceLogger.debug("DB_QUERY | Method: {} | Duration: {}ms | Rows: {}",
                    methodName, duration, rowCount);
        }
    }
}