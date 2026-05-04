package com.library.library_management_system.service;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Service
public class LibraryMetricsService {

    private final Counter booksIssuedCounter;
    private final Counter booksReturnedCounter;
    private final Counter overdueCounter;
    private final Counter readersRegisteredCounter;
    private final Timer borrowProcessTimer;
    private final Timer returnProcessTimer;
    private final AtomicInteger activeReaders;
    private final MeterRegistry meterRegistry;

    public LibraryMetricsService(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;

        // 3.1 Выдано книг
        this.booksIssuedCounter = Counter.builder("library.books.issued")
                .description("Total number of books issued")
                .tag("type", "borrowing")
                .register(meterRegistry);

        // 3.2 Возвращено книг
        this.booksReturnedCounter = Counter.builder("library.books.returned")
                .description("Total number of books returned")
                .tag("type", "returning")
                .register(meterRegistry);

        // 3.3 Зарегистрировано читателей
        this.readersRegisteredCounter = Counter.builder("library.readers.registered")
                .description("Total number of registered readers")
                .register(meterRegistry);

        // Активные читатели (Gauge)
        this.activeReaders = new AtomicInteger(0);
        Gauge.builder("library.readers.active", activeReaders, AtomicInteger::get)
                .description("Number of active readers with borrowed books")
                .register(meterRegistry);

        // 3.4 Просроченные возвраты
        this.overdueCounter = Counter.builder("library.books.overdue")
                .description("Number of overdue book returns")
                .tag("status", "overdue")
                .register(meterRegistry);

        // 3.5 Среднее время обработки запросов
        this.borrowProcessTimer = Timer.builder("library.process.borrow")
                .description("Time taken to process book borrowing")
                .register(meterRegistry);

        this.returnProcessTimer = Timer.builder("library.process.return")
                .description("Time taken to process book return")
                .register(meterRegistry);
    }

    // Метрики выдачи книг
    public void recordBookIssued() {
        booksIssuedCounter.increment();
        log.debug("Book issued metric recorded");
    }

    public void recordBookIssued(String bookCategory) {
        Counter.builder("library.books.issued.by.category")
                .tag("category", bookCategory)
                .register(meterRegistry)
                .increment();
    }

    // Метрики возврата книг
    public void recordBookReturned() {
        booksReturnedCounter.increment();
        log.debug("Book returned metric recorded");
    }

    public void recordBookReturned(boolean isOverdue) {
        if (isOverdue) {
            overdueCounter.increment();
            log.info("Overdue book return recorded");
        }
        booksReturnedCounter.increment();
    }

    // Метрики читателей
    public void recordReaderRegistered() {
        readersRegisteredCounter.increment();
        log.info("New reader registration recorded");
    }

    public void updateActiveReaders(int count) {
        activeReaders.set(count);
    }

    public void incrementActiveReaders() {
        activeReaders.incrementAndGet();
    }

    public void decrementActiveReaders() {
        activeReaders.decrementAndGet();
    }

    // Таймеры для процессов
    public Timer.Sample startBorrowTimer() {
        return Timer.start(meterRegistry);
    }

    public void recordBorrowTime(Timer.Sample sample) {
        sample.stop(borrowProcessTimer);
    }

    public Timer.Sample startReturnTimer() {
        return Timer.start(meterRegistry);
    }

    public void recordReturnTime(Timer.Sample sample) {
        sample.stop(returnProcessTimer);
    }

    // Метрика просрочки
    public void recordOverdue() {
        overdueCounter.increment();
    }
}