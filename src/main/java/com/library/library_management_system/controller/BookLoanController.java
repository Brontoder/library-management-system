// File: src/main/java/com/library/library_management_system/controller/BookLoanController.java

package com.library.library_management_system.controller;

import com.library.library_management_system.dto.BookLoanDto;
import com.library.library_management_system.dto.BorrowRequestDto; // Используем старый DTO для выдачи
import com.library.library_management_system.dto.OverdueLoanDto;
import com.library.library_management_system.service.BookLoansService; // <--- ИСПОЛЬЗУЕМ BookLoansService
import io.micrometer.core.annotation.Timed;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/loans")
@RequiredArgsConstructor
public class BookLoanController {


    private final BookLoansService bookLoansService;

    /**
     * POST /api/loans - Выдать книгу
     * Использует DTO BorrowRequestDto, как и в исходном сервисе.
     * ✅ Добавлена метрика для отслеживания времени выполнения API
     */
    @PostMapping
    @Timed(
            value = "library.api.borrow",
            description = "Time to process book borrowing request",
            percentiles = {0.5, 0.95, 0.99}
    )
    public ResponseEntity<BookLoanDto> borrowBook(@Valid @RequestBody BorrowRequestDto request) {
        BookLoanDto newLoan = bookLoansService.borrowBook(request);
        return new ResponseEntity<>(newLoan, HttpStatus.CREATED);
    }

    /**
     * PUT /api/loans/{id}/return - Вернуть книгу
     * Извлекает `id` из пути и напрямую передает его в сервис.
     * ✅ Добавлена метрика для отслеживания времени выполнения API
     */
    @PutMapping("/{id}/return")
    @Timed(
            value = "library.api.return",
            description = "Time to process book return request",
            percentiles = {0.5, 0.95, 0.99}
    )
    public ResponseEntity<BookLoanDto> returnBook(@PathVariable("id") Long loanId) {
        BookLoanDto updatedLoan = bookLoansService.returnBook(loanId);
        return ResponseEntity.ok(updatedLoan);
    }

    /**
     * GET /api/loans/reader/{readerId} - История читателя
     * Путь соответствует спецификации.
     * ✅ Добавлена метрика для отслеживания времени выполнения API
     */
    @GetMapping("/reader/{readerId}")
    @Timed(
            value = "library.api.reader_history",
            description = "Time to fetch reader borrowing history",
            percentiles = {0.5, 0.95, 0.99}
    )
    public ResponseEntity<Page<BookLoanDto>> getReaderHistory(@PathVariable Long readerId,
                                                              @PageableDefault(
                                                                      page = 0,
                                                                      size = 10,
                                                                      sort = "borrowDate",
                                                                      direction = Sort.Direction.DESC
                                                              )
                                                              Pageable pageable) {
        Page<BookLoanDto> history = bookLoansService.getReaderHistory(readerId, pageable);
        return ResponseEntity.ok(history);
    }

    /**
     * GET /api/loans/overdue - Просроченные книги
     * ✅ Добавлена метрика для отслеживания времени выполнения API
     */
    @GetMapping("/overdue")
    @Timed(
            value = "library.api.overdue_loans",
            description = "Time to fetch overdue loans",
            percentiles = {0.5, 0.95, 0.99}
    )
    public ResponseEntity<Page<OverdueLoanDto>> getOverdueLoans(
            @PageableDefault(
                    page = 0,
                    size = 10,
                    sort = "borrowDate",
                    direction = Sort.Direction.DESC
            )Pageable pageable) {
        Page<OverdueLoanDto> overdueLoans = bookLoansService.getOverdueLoans(pageable);
        return ResponseEntity.ok(overdueLoans);
    }

    /**
     * ✅ НОВЫЙ ENDPOINT: Получить количество активных читателей
     * GET /api/loans/stats/active-readers
     * Полезно для дашбордов и мониторинга
     */
    @GetMapping("/stats/active-readers")
    @Timed(
            value = "library.api.active_readers",
            description = "Time to count active readers"
    )
    public ResponseEntity<Integer> getActiveReadersCount() {
        int count = bookLoansService.getActiveReadersCount();
        return ResponseEntity.ok(count);
    }

    /**
     * ✅ НОВЫЙ ENDPOINT: Получить количество просроченных книг
     * GET /api/loans/stats/overdue-count
     * Полезно для быстрой проверки состояния библиотеки
     */
    @GetMapping("/stats/overdue-count")
    @Timed(
            value = "library.api.overdue_count",
            description = "Time to count overdue books"
    )
    public ResponseEntity<Integer> getOverdueCount() {
        int count = bookLoansService.getOverdueCount();
        return ResponseEntity.ok(count);
    }

    /**
     * Поиск записей о выдаче книг с гибкой фильтрацией
     * GET /api/loans/search
     * Позволяет искать по читателю, книге, статусу возврата и просрочке.
     * Поддерживает комбинирование параметров и пагинацию.
     */
    @GetMapping("/search")
    @Transactional(readOnly = true)
    public Page<BookLoanDto> searchLoans(
            @RequestParam(required = false) Long readerId,
            @RequestParam(required = false) Long bookId,
            @RequestParam(required = false) Boolean returned,
            @RequestParam(required = false) Boolean overdue,
            Pageable pageable) {

        return bookLoansService.searchLoans(readerId, bookId, returned, overdue, pageable);
    }



}

