package com.library.library_management_system.config;

public class LoggerConstants {

    // Названия специальных логгеров
    public static final String AUDIT_LOGGER = "AUDIT";
    public static final String PERFORMANCE_LOGGER = "PERFORMANCE";

    // Шаблоны сообщений для аудита
    public static final String AUDIT_BOOK_ADDED = "BOOK_ADDED | User: {} | BookId: {} | Title: {}";
    public static final String AUDIT_BOOK_DELETED = "BOOK_DELETED | User: {} | BookId: {} | Title: {}";
    public static final String AUDIT_BOOK_ISSUED = "BOOK_ISSUED | User: {} | BookId: {} | PatronId: {}";
    public static final String AUDIT_BOOK_RETURNED = "BOOK_RETURNED | User: {} | BookId: {} | PatronId: {}";

    // Шаблоны для производительности
    public static final String PERF_METHOD_EXECUTION = "METHOD: {} | Duration: {}ms";
    public static final String PERF_DB_QUERY = "DB_QUERY: {} | Duration: {}ms | RowCount: {}";

    private LoggerConstants() {
        // Prevent instantiation
    }
}