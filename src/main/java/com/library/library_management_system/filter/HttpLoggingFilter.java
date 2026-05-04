package com.library.library_management_system.filter;

import com.library.library_management_system.config.LoggerConstants;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;
import com.library.library_management_system.util.SensitiveDataMasker;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Enumeration;

/**
 * Единый фильтр для логирования всех HTTP-запросов, ответов и производительности
 */
@Slf4j
@Component
public class HttpLoggingFilter implements Filter {

    private static final Logger performanceLogger =
            LoggerFactory.getLogger(LoggerConstants.PERFORMANCE_LOGGER);

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        // Пропускаем служебные endpoints
        if (shouldSkipLogging(httpRequest)) {
            chain.doFilter(request, response);
            return;
        }

        // Оборачиваем запрос и ответ для возможности чтения тела несколько раз
        ContentCachingRequestWrapper wrappedRequest = new ContentCachingRequestWrapper(httpRequest);
        ContentCachingResponseWrapper wrappedResponse = new ContentCachingResponseWrapper(httpResponse);

        long startTime = System.currentTimeMillis();

        try {
            // Логируем входящий запрос
            logRequest(wrappedRequest);

            // Выполняем запрос
            chain.doFilter(wrappedRequest, wrappedResponse);

            // Логируем ответ и производительность
            long duration = System.currentTimeMillis() - startTime;
            logResponse(wrappedRequest, wrappedResponse, duration);
            logPerformance(wrappedRequest, wrappedResponse, duration);

        } catch (Exception ex) {
            // Логируем ошибку
            long duration = System.currentTimeMillis() - startTime;
            logError(wrappedRequest, ex, duration);
            throw ex;
        } finally {
            // ВАЖНО: копируем тело ответа обратно в оригинальный response
            wrappedResponse.copyBodyToResponse();
        }
    }

    /**
     * Проверка, нужно ли пропустить логирование
     */
    private boolean shouldSkipLogging(HttpServletRequest request) {
        String uri = request.getRequestURI();
        return uri.startsWith("/actuator") ||
                uri.startsWith("/api/test") ||
                uri.startsWith("/swagger") ||
                uri.startsWith("/v3/api-docs");
    }

    /**
     * Логирование входящего запроса
     */
    private void logRequest(ContentCachingRequestWrapper request) {
        String method = request.getMethod();
        String uri = request.getRequestURI();
        String queryString = request.getQueryString();
        String fullUrl = queryString != null ? uri + "?" + queryString : uri;

        log.info("→ HTTP {} {}", method, fullUrl);

        // В debug режиме логируем заголовки
        if (log.isDebugEnabled()) {
            log.debug("  Headers: {}", getHeaders(request));
        }

        // Логируем тело запроса только для POST/PUT/PATCH
        if (hasBody(method)) {
            String body = getRequestBody(request);
            if (!body.isEmpty() && log.isDebugEnabled()) {
                log.debug("  Request Body: {}", body);
            }
        }
    }

    /**
     * Логирование ответа
     */
    private void logResponse(ContentCachingRequestWrapper request,
                             ContentCachingResponseWrapper response,
                             long duration) {
        int status = response.getStatus();
        String method = request.getMethod();
        String uri = request.getRequestURI();

        // Разный уровень логирования в зависимости от статуса
        if (status >= 500) {
            log.error("← HTTP {} {} | Status: {} | Duration: {}ms", method, uri, status, duration);
        } else if (status >= 400) {
            log.warn("← HTTP {} {} | Status: {} | Duration: {}ms", method, uri, status, duration);
        } else {
            log.info("← HTTP {} {} | Status: {} | Duration: {}ms", method, uri, status, duration);
        }

        // Логируем тело ответа в debug режиме
        if (log.isDebugEnabled()) {
            String responseBody = getResponseBody(response);
            if (!responseBody.isEmpty()) {
                log.debug("  Response Body: {}", responseBody);
            }
        }
    }

    /**
     * Логирование производительности
     */
    private void logPerformance(ContentCachingRequestWrapper request,
                                ContentCachingResponseWrapper response,
                                long duration) {
        String method = request.getMethod();
        String uri = request.getRequestURI();
        int status = response.getStatus();

        // Логируем производительность HTTP-запросов
        if (duration > 1000) {
            performanceLogger.warn("SLOW_HTTP_REQUEST | {} {} | Status: {} | Duration: {}ms",
                    method, uri, status, duration);
        } else if (duration > 500) {
            performanceLogger.info("MODERATE_HTTP_REQUEST | {} {} | Status: {} | Duration: {}ms",
                    method, uri, status, duration);
        } else {
            performanceLogger.debug("HTTP_REQUEST | {} {} | Status: {} | Duration: {}ms",
                    method, uri, status, duration);
        }
    }

    /**
     * Логирование ошибки
     */
    private void logError(ContentCachingRequestWrapper request, Exception ex, long duration) {
        String method = request.getMethod();
        String uri = request.getRequestURI();

        log.error("✗ HTTP_REQUEST_ERROR | {} {} | Duration: {}ms | Error: {}",
                method, uri, duration, ex.getMessage(), ex);

        performanceLogger.error("HTTP_REQUEST_ERROR | {} {} | Duration: {}ms | Error: {}",
                method, uri, duration, ex.getMessage());
    }

    /**
     * Получение заголовков запроса
     */
    private String getHeaders(HttpServletRequest request) {
        StringBuilder headers = new StringBuilder();
        Enumeration<String> headerNames = request.getHeaderNames();

        while (headerNames.hasMoreElements()) {
            String headerName = headerNames.nextElement();
            String headerValue = request.getHeader(headerName);

            // Маскируем чувствительные заголовки
            if (isSensitiveHeader(headerName)) {
                headerValue = "***MASKED***";
            }

            headers.append(headerName).append("=").append(headerValue);
            if (headerNames.hasMoreElements()) {
                headers.append(", ");
            }
        }

        return headers.toString();
    }

    /**
     * Получение тела запроса
     */
    private String getRequestBody(ContentCachingRequestWrapper request) {
        byte[] content = request.getContentAsByteArray();
        if (content.length > 0) {
            String body = new String(content, StandardCharsets.UTF_8);
            // Маскируем конфиденциальные данные в JSON
            body = SensitiveDataMasker.maskJsonString(body);
            // Ограничиваем размер логируемого тела
            return body.length() > 1000 ? body.substring(0, 1000) + "... (truncated)" : body;
        }
        return "";
    }

    /**
     * Получение тела ответа
     */
    private String getResponseBody(ContentCachingResponseWrapper response) {
        byte[] content = response.getContentAsByteArray();
        if (content.length > 0) {
            String body = new String(content, StandardCharsets.UTF_8);
            // Маскируем конфиденциальные данные в JSON
            body = SensitiveDataMasker.maskJsonString(body);
            // Ограничиваем размер логируемого тела
            return body.length() > 1000 ? body.substring(0, 1000) + "... (truncated)" : body;
        }
        return "";
    }

    /**
     * Проверка, должен ли метод иметь тело
     */
    private boolean hasBody(String method) {
        return "POST".equals(method) || "PUT".equals(method) || "PATCH".equals(method);
    }

    /**
     * Проверка, является ли заголовок конфиденциальным
     */
    private boolean isSensitiveHeader(String headerName) {
        String lowerCaseName = headerName.toLowerCase();
        return lowerCaseName.contains("authorization") ||
                lowerCaseName.contains("password") ||
                lowerCaseName.contains("token") ||
                lowerCaseName.contains("secret") ||
                lowerCaseName.contains("cookie");
    }
}