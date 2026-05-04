package com.library.library_management_system.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Аннотация для маркировки методов, требующих аудита.
 * Все вызовы помеченных методов будут логироваться в audit.log
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Auditable {

    /**
     * Тип операции для аудита
     */
    String action() default "";

    /**
     * Описание операции
     */
    String description() default "";
}