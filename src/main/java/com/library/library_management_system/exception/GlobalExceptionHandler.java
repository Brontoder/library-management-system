package com.library.library_management_system.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Глобальный обработчик исключений с логированием
 */

@Slf4j

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    /**
     * Обработка ошибок валидации от @Valid
     */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        log.error("🔥 МОЙ handler сработал");

        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        // Логируем ошибки валидации
        //String errorFields = errors.entrySet().stream()
        //        .map(entry -> entry.getKey() + "=" + entry.getValue())
        //        .collect(Collectors.joining(", "));

        log.warn("Validation failed | Path: {} | Errors: {}",
                request.getDescription(false), errors);

        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("error", HttpStatus.BAD_REQUEST.getReasonPhrase());
        body.put("message", "Ошибка валидации");
        body.put("errors", errors);
        body.put("path", request.getDescription(false).replace("uri=", ""));

        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }

    /**
     * Обработка дублирования ресурсов
     */
    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<Object> handleDuplicateResourceException(
            DuplicateResourceException ex, WebRequest request) {

        log.warn("DuplicateResourceException | Path: {} | Message: {}",
                request.getDescription(false), ex.getMessage());

        Map<String, Object> error = buildErrorResponse(
                ex.getMessage(),
                HttpStatus.CONFLICT,
                request
        );

        return new ResponseEntity<>(error, HttpStatus.CONFLICT);
    }

    /**
     * Обработка отсутствия ресурса
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Object> handleResourceNotFoundException(
            ResourceNotFoundException ex, WebRequest request) {

        log.warn(">>> 404 HANDLER TRIGGERED <<<");

        log.warn("ResourceNotFoundException | Path: {} | Message: {}",
                request.getDescription(false), ex.getMessage());

        Map<String, Object> error = buildErrorResponse(
                ex.getMessage(),
                HttpStatus.NOT_FOUND,
                request
        );

        return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
    }

    /**
     * Обработка IllegalStateException (бизнес-логика)
     */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Object> handleIllegalStateException(
            IllegalStateException ex, WebRequest request) {

        log.warn("IllegalStateException | Path: {} | Message: {}",
                request.getDescription(false), ex.getMessage());

        Map<String, Object> error = buildErrorResponse(
                ex.getMessage(),
                HttpStatus.BAD_REQUEST,
                request
        );

        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    /**
     * Обработка IllegalArgumentException (некорректные аргументы)
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Object> handleIllegalArgumentException(
            IllegalArgumentException ex, WebRequest request) {

        log.warn("IllegalArgumentException | Path: {} | Message: {}",
                request.getDescription(false), ex.getMessage());

        Map<String, Object> error = buildErrorResponse(
                ex.getMessage(),
                HttpStatus.BAD_REQUEST,
                request
        );

        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    /**
     * Обработка DataIntegrityViolationException (нарушение ограничений БД)
     */
    @ExceptionHandler(org.springframework.dao.DataIntegrityViolationException.class)
    public ResponseEntity<Object> handleDataIntegrityViolation(
            org.springframework.dao.DataIntegrityViolationException ex, WebRequest request) {

        log.error("DataIntegrityViolationException | Path: {} | Message: {}",
                request.getDescription(false), ex.getMessage());

        String userMessage = "Нарушение ограничений целостности данных. " +
                "Возможно, запись уже существует или связана с другими данными.";

        Map<String, Object> error = buildErrorResponse(
                userMessage,
                HttpStatus.CONFLICT,
                request
        );

        return new ResponseEntity<>(error, HttpStatus.CONFLICT);
    }

    /**
     * Обработка всех остальных исключений
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleGlobalException(
            Exception ex, WebRequest request) {

        log.error(">>> EXCEPTION TYPE: {}", ex.getClass().getName());

        log.error("Unexpected exception | Path: {} | Type: {} | Message: {}",
                request.getDescription(false),
                ex.getClass().getSimpleName(),
                ex.getMessage(),
                ex);

        Map<String, Object> error = buildErrorResponse(
                "Произошла внутренняя ошибка сервера. Пожалуйста, попробуйте позже.",
                HttpStatus.INTERNAL_SERVER_ERROR,
                request
        );

        return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Вспомогательный метод для построения стандартного ответа об ошибке
     */
    private Map<String, Object> buildErrorResponse(
            String message, HttpStatus status, WebRequest request) {

        Map<String, Object> errorDetails = new HashMap<>();
        errorDetails.put("timestamp", LocalDateTime.now());
        errorDetails.put("status", status.value());
        errorDetails.put("error", status.getReasonPhrase());
        errorDetails.put("message", message);
        errorDetails.put("path", request.getDescription(false).replace("uri=", ""));

        return errorDetails;
    }


    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            org.springframework.http.converter.HttpMessageNotReadableException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        log.warn("JSON parse error | Path: {} | Message: {}",
                request.getDescription(false), ex.getMessage());

        Map<String, Object> error = buildErrorResponse(
                "Некорректный формат JSON или неверные типы данных",
                HttpStatus.BAD_REQUEST,
                request
        );

        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }







}