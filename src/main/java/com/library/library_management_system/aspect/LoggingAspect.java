package com.library.library_management_system.aspect;

import com.library.library_management_system.util.SensitiveDataMasker;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * Аспект для автоматического логирования вызовов методов в сервисах
 */
@Slf4j
@Aspect
@Component
public class LoggingAspect {

    /**
     * Pointcut для всех методов в пакете service
     */
    @Pointcut("execution(* com.library.library_management_system.service..*(..))")
    public void serviceMethods() {}

    /**
     * Pointcut для всех методов в контроллерах
     */
    @Pointcut("execution(* com.library.library_management_system.controller..*(..))")
    public void controllerMethods() {}

    /**
     * Логирование перед выполнением метода сервиса
     */
    @Before("serviceMethods()")
    public void logBeforeService(JoinPoint joinPoint) {
        String methodName = joinPoint.getSignature().toShortString();
        Object[] args = joinPoint.getArgs();

        log.debug("→ Вызов метода сервиса: {} с параметрами: {}",
                methodName, Arrays.toString(args));
    }

    /**
     * Логирование после успешного выполнения метода сервиса
     */
    @AfterReturning(pointcut = "serviceMethods()", returning = "result")
    public void logAfterReturningService(JoinPoint joinPoint, Object result) {
        String methodName = joinPoint.getSignature().toShortString();

        log.debug("← Метод {} выполнен успешно. Результат: {}",
                methodName, result != null ? result.toString() : "void");
    }

    /**
     * Логирование при возникновении исключения
     */
    @AfterThrowing(pointcut = "serviceMethods()", throwing = "exception")
    public void logAfterThrowingService(JoinPoint joinPoint, Throwable exception) {
        String methodName = joinPoint.getSignature().toShortString();

        log.error("✗ Ошибка в методе {}: {}",
                methodName, exception.getMessage(), exception);
    }

    /**
     * Логирование вызовов контроллеров
     */
    @Before("controllerMethods()")
    public void logBeforeController(JoinPoint joinPoint) {
        String methodName = joinPoint.getSignature().toShortString();
        Object[] args = joinPoint.getArgs();

        log.info("HTTP запрос: {} с параметрами: {}",
                methodName, Arrays.toString(args));
    }

    /**
     * Маскирует аргументы метода
     */
    private String maskArguments(Object[] args) {
        if (args == null || args.length == 0) {
            return "[]";
        }

        return Arrays.stream(args)
                .map(SensitiveDataMasker::maskSensitiveData)
                .collect(Collectors.joining(", ", "[", "]"));
    }

    /**
     * Маскирует результат выполнения метода
     */
    private String maskResult(Object result) {
        if (result == null) {
            return "null";
        }

        return SensitiveDataMasker.maskSensitiveData(result);
    }
}