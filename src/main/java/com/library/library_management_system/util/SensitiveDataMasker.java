package com.library.library_management_system.util;

import com.library.library_management_system.annotation.Sensitive;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.Field;
import java.security.MessageDigest;
import java.util.Base64;
import com.library.library_management_system.util.SensitiveDataMasker;

/**
 * Утилита для маскирования конфиденциальных данных в логах
 */
@Slf4j
public class SensitiveDataMasker {

    private static final String FULL_MASK = "***MASKED***";
    private static final String HASH_PREFIX = "hash:";

    /**
     * Маскирует конфиденциальные поля объекта для безопасного логирования
     */
    public static String maskSensitiveData(Object object) {
        if (object == null) {
            return "null";
        }

        // Для примитивов и String без @Sensitive возвращаем как есть
        if (isPrimitiveOrWrapper(object.getClass())) {
            return String.valueOf(object);
        }

        StringBuilder result = new StringBuilder();
        result.append(object.getClass().getSimpleName()).append("{");

        Field[] fields = object.getClass().getDeclaredFields();
        boolean first = true;

        for (Field field : fields) {
            field.setAccessible(true);

            try {
                Object value = field.get(object);

                if (!first) {
                    result.append(", ");
                }
                first = false;

                result.append(field.getName()).append("=");

                // Проверяем наличие аннотации @Sensitive
                if (field.isAnnotationPresent(Sensitive.class)) {
                    Sensitive sensitive = field.getAnnotation(Sensitive.class);
                    result.append(maskValue(value, sensitive.type()));
                } else {
                    result.append(value);
                }

            } catch (IllegalAccessException e) {
                log.warn("Не удалось получить доступ к полю: {}", field.getName());
                result.append("???");
            }
        }

        result.append("}");
        return result.toString();
    }

    /**
     * Маскирует отдельное значение в зависимости от типа маскирования
     */
    private static String maskValue(Object value, Sensitive.MaskType type) {
        if (value == null) {
            return "null";
        }

        String strValue = String.valueOf(value);

        return switch (type) {
            case FULL -> FULL_MASK;
            case PARTIAL -> maskPartial(strValue);
            case HASH -> HASH_PREFIX + hashValue(strValue);
        };
    }

    /**
     * Частичное маскирование (оставляет начало и конец)
     */
    private static String maskPartial(String value) {
        if (value == null || value.isEmpty()) {
            return FULL_MASK;
        }

        int length = value.length();

        // Для email: a****@example.com
        if (value.contains("@")) {
            String[] parts = value.split("@");
            if (parts.length == 2) {
                String localPart = parts[0];
                String domain = parts[1];

                if (localPart.length() <= 2) {
                    return "***@" + domain;
                }

                return localPart.charAt(0) + "***" + localPart.charAt(localPart.length() - 1) + "@" + domain;
            }
        }

        // Для телефона: +7***1234
        if (value.startsWith("+")) {
            if (length <= 6) {
                return FULL_MASK;
            }
            return value.substring(0, 2) + "***" + value.substring(length - 4);
        }

        // Для обычных строк: показываем первые 2 и последние 2 символа
        if (length <= 4) {
            return FULL_MASK;
        }

        return value.substring(0, 2) + "***" + value.substring(length - 2);
    }

    /**
     * Хеширование значения (для уникальной идентификации без раскрытия)
     */
    private static String hashValue(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(value.getBytes());
            return Base64.getEncoder().encodeToString(hash).substring(0, 12);
        } catch (Exception e) {
            log.error("Ошибка при хешировании значения", e);
            return "HASH_ERROR";
        }
    }

    /**
     * Маскирует строку напрямую (без использования рефлексии)
     */
    public static String maskString(String value, Sensitive.MaskType type) {
        return maskValue(value, type);
    }

    /**
     * Проверяет, является ли класс примитивом или оберткой
     */
    private static boolean isPrimitiveOrWrapper(Class<?> type) {
        return type.isPrimitive() ||
                type == String.class ||
                type == Integer.class ||
                type == Long.class ||
                type == Double.class ||
                type == Float.class ||
                type == Boolean.class ||
                type == Byte.class ||
                type == Short.class ||
                type == Character.class;
    }

    /**
     * Маскирует JSON строку (заменяет значения конфиденциальных полей)
     */
    public static String maskJsonString(String json) {
        if (json == null || json.isEmpty()) {
            return json;
        }

        // Список конфиденциальных полей для маскирования в JSON
        String[] sensitiveFields = {
                "password", "token", "secret", "apiKey", "accessToken",
                "refreshToken", "authorization", "credit_card", "ssn"
        };

        String result = json;
        for (String field : sensitiveFields) {
            // Паттерн: "fieldName":"value" или "fieldName":value
            result = result.replaceAll(
                    "\"" + field + "\"\\s*:\\s*\"[^\"]*\"",
                    "\"" + field + "\":\"" + FULL_MASK + "\""
            );
        }

        return result;
    }
}