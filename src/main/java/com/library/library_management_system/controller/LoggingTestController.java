package com.library.library_management_system.controller;

import com.library.library_management_system.config.LoggerConstants;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/test/logging")
public class LoggingTestController {

    private static final Logger auditLogger = LoggerFactory.getLogger(LoggerConstants.AUDIT_LOGGER);
    private static final Logger performanceLogger = LoggerFactory.getLogger(LoggerConstants.PERFORMANCE_LOGGER);

    @GetMapping("/all")
    public String testAllLogs() {
        // Обычные логи (идут в application.log)
        log.trace("TRACE сообщение");
        log.debug("DEBUG сообщение");
        log.info("INFO сообщение");
        log.warn("WARN сообщение");
        log.error("ERROR сообщение");

        // Аудит логи (идут в audit.log)
        auditLogger.info(LoggerConstants.AUDIT_BOOK_ADDED, "admin", 123, "Java Programming");
        auditLogger.info(LoggerConstants.AUDIT_BOOK_ISSUED, "librarian", 123, 456);

        // Performance логи (идут в performance.log)
        performanceLogger.info(LoggerConstants.PERF_METHOD_EXECUTION, "saveBook()", 45);
        performanceLogger.info(LoggerConstants.PERF_DB_QUERY, "SELECT * FROM books", 120, 50);

        return "Логи созданы! Проверьте папку logs/";
    }

    @GetMapping("/audit")
    public String testAuditLog() {
        auditLogger.info(LoggerConstants.AUDIT_BOOK_ADDED, "testUser", 999, "Test Book");
        return "Audit log created";
    }

    @GetMapping("/performance")
    public String testPerformanceLog() {
        performanceLogger.info(LoggerConstants.PERF_METHOD_EXECUTION, "testMethod()", 123);
        return "Performance log created";
    }

    @GetMapping("/error")
    public String testErrorLog() {
        try {
            throw new RuntimeException("Тестовая ошибка для логирования");
        } catch (Exception e) {
            log.error("Произошла ошибка при тестировании", e);
        }
        return "Error log created";
    }
}