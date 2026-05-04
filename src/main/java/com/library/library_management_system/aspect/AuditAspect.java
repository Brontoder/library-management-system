package com.library.library_management_system.aspect;

import com.library.library_management_system.annotation.Auditable;
import com.library.library_management_system.config.LoggerConstants;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;

/**
 * Аспект для аудита критичных операций
 */
@Aspect
@Component
public class AuditAspect {

    private static final Logger auditLogger =
            LoggerFactory.getLogger(LoggerConstants.AUDIT_LOGGER);

    private static final DateTimeFormatter formatter =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Аудит успешного выполнения метода с аннотацией @Auditable
     */
    @AfterReturning(
            pointcut = "@annotation(auditable)",
            returning = "result"
    )
    public void auditSuccessfulOperation(JoinPoint joinPoint,
                                         Auditable auditable,
                                         Object result) {
        String timestamp = LocalDateTime.now().format(formatter);
        String methodName = joinPoint.getSignature().toShortString();
        String action = auditable.action();
        String description = auditable.description();
        Object[] args = joinPoint.getArgs();

        auditLogger.info(
                "AUDIT_SUCCESS | Time: {} | Action: {} | Method: {} | Description: {} | Args: {} | Result: {}",
                timestamp, action, methodName, description,
                Arrays.toString(args), result != null ? result.toString() : "void"
        );
    }

    /**
     * Аудит неудачного выполнения метода с аннотацией @Auditable
     */
    @AfterThrowing(
            pointcut = "@annotation(auditable)",
            throwing = "exception"
    )
    public void auditFailedOperation(JoinPoint joinPoint,
                                     Auditable auditable,
                                     Throwable exception) {
        String timestamp = LocalDateTime.now().format(formatter);
        String methodName = joinPoint.getSignature().toShortString();
        String action = auditable.action();
        String description = auditable.description();
        Object[] args = joinPoint.getArgs();

        auditLogger.error(
                "AUDIT_FAILURE | Time: {} | Action: {} | Method: {} | Description: {} | Args: {} | Error: {}",
                timestamp, action, methodName, description,
                Arrays.toString(args), exception.getMessage()
        );
    }
}