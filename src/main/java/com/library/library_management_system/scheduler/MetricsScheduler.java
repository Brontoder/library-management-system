package com.library.library_management_system.scheduler;

import com.library.library_management_system.service.BookLoansService;
import com.library.library_management_system.service.LibraryMetricsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@EnableScheduling
@RequiredArgsConstructor
public class MetricsScheduler {

    private final LibraryMetricsService metricsService;
    private final BookLoansService bookLoansService; // ✅ Используем существующий сервис!

    /**
     * Обновляем счётчик активных читателей каждую минуту
     */
    @Scheduled(fixedRate = 60000)
    public void updateActiveReadersCount() {
        int count = bookLoansService.getActiveReadersCount();
        metricsService.updateActiveReaders(count);
        log.debug("Updated active readers count: {}", count);
    }

    /**
     * Проверяем просроченные книги каждый час
     */
    @Scheduled(cron = "0 0 * * * *")
    public void checkOverdueBooks() {
        int overdueCount = bookLoansService.getOverdueCount();

        if (overdueCount > 0) {
            log.warn("Found {} overdue books", overdueCount);
        } else {
            log.info("No overdue books at the moment");
        }
    }
}