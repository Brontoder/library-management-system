package com.library.library_management_system.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Аннотация для маркировки конфиденциальных полей,
 * которые должны маскироваться в логах
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Sensitive {

    /**
     * Тип маскирования
     */
    MaskType type() default MaskType.FULL;

    /**
     * Типы маскирования
     */
    enum MaskType {
        FULL,       // Полное скрытие: "***"
        PARTIAL,    // Частичное: "a****@example.com"
        HASH        // Хеш: "hash:abc123..."
    }
}