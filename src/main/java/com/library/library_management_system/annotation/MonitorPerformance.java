package com.library.library_management_system.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Аннотация для автоматического мониторинга производительности методов
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface MonitorPerformance {

    /**
     * Порог времени выполнения в миллисекундах, после которого выдается предупреждение
     * По умолчанию: 1000ms (1 секунда)
     */
    long thresholdMs() default 1000;

    /**
     * Описание операции для логов
     */
    String operation() default "";

    /**
     * Критичность операции
     */
    boolean critical() default false;
}