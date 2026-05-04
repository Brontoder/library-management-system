package com.library.library_management_system.service;

import com.library.library_management_system.annotation.Auditable;
import com.library.library_management_system.annotation.MonitorPerformance;
import com.library.library_management_system.dto.BookLoanDto;
import com.library.library_management_system.dto.BorrowRequestDto;
import com.library.library_management_system.dto.OverdueLoanDto;
import com.library.library_management_system.exception.ResourceNotFoundException;
import com.library.library_management_system.mapper.BookLoansMapper;
import com.library.library_management_system.model.Book;
import com.library.library_management_system.model.BookLoans;
import com.library.library_management_system.model.Reader;
import com.library.library_management_system.repository.BookLoansRepository;
import com.library.library_management_system.repository.BookRepository;
import com.library.library_management_system.repository.ReaderRepository;
import io.micrometer.core.instrument.Timer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.dao.TransientDataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import specification.BookLoansSpecification;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookLoansService {

    private final BookLoansRepository bookLoansRepository;
    private final BookRepository bookRepository;
    private final ReaderRepository readerRepository;
    private final BookLoansMapper bookLoansMapper;
    private final LibraryMetricsService metricsService;

    @Transactional
    @Auditable(action = "BORROW_BOOK", description = "Выдача книги")
    @MonitorPerformance(operation = "BORROW_BOOK", thresholdMs = 1500, critical = true)
    @Retryable(
            retryFor = {
                    TransientDataAccessException.class,
                    OptimisticLockingFailureException.class,
                    DataAccessException.class
            },
            noRetryFor = {
                    ResourceNotFoundException.class,
                    IllegalStateException.class
            },
            maxAttempts = 3,
            backoff = @Backoff(delay = 1000, multiplier = 2, maxDelay = 5000)
    )
    public BookLoanDto borrowBook(BorrowRequestDto request) {

        Timer.Sample sample = metricsService.startBorrowTimer();

        try {
            Book book = bookRepository.findById(request.getBookId())
                    .orElseThrow(() -> new ResourceNotFoundException("Книга", "id", request.getBookId()));

            Reader reader = readerRepository.findById(request.getReaderId())
                    .orElseThrow(() -> new ResourceNotFoundException("Читатель", "id", request.getReaderId()));

            if (book.getAvailableCopies() <= 0) {
                throw new IllegalStateException("Нет доступных экземпляров книги");
            }

            BookLoans loan = new BookLoans();
            loan.setBook(book);
            loan.setReader(reader);
            loan.setBorrowDate(LocalDate.now());
            loan.setDueDate(request.getDueDate());

            book.setAvailableCopies(book.getAvailableCopies() - 1);
            bookRepository.save(book);

            BookLoans saved = bookLoansRepository.save(loan);

            metricsService.recordBookIssued();
            metricsService.incrementActiveReaders();

            return bookLoansMapper.toDto(saved);

        } finally {
            metricsService.recordBorrowTime(sample);
        }
    }

    @Recover
    public BookLoanDto recoverBorrowBook(Exception ex, BorrowRequestDto request) {

        Throwable cause = ex.getCause();
        log.error(">>> BORROW RECOVER <<<");
        log.error("TYPE: {}", ex.getClass().getName());
        log.error("MESSAGE: {}", ex.getMessage(), ex);

        throw new IllegalStateException("Ошибка БД при выдаче книги", ex);
    }

    @Transactional
    @Auditable(action = "RETURN_BOOK", description = "Возврат книги")
    @MonitorPerformance(operation = "RETURN_BOOK", thresholdMs = 1500, critical = true)
    @Retryable(
            retryFor = {
                    TransientDataAccessException.class,
                    OptimisticLockingFailureException.class,
                    DataAccessException.class
            },
            noRetryFor = {
                    ResourceNotFoundException.class,
                    IllegalStateException.class
            },
            maxAttempts = 3,
            backoff = @Backoff(delay = 1000, multiplier = 2, maxDelay = 5000)
    )
    public BookLoanDto returnBook(Long loanId) {

        Timer.Sample sample = metricsService.startReturnTimer();

        try {
            BookLoans loan = bookLoansRepository.findById(loanId)
                    .orElseThrow(() -> new ResourceNotFoundException("Выдача", "id", loanId));

            if (loan.getReturnDate() != null) {
                throw new IllegalStateException("Книга уже возвращена");
            }

            loan.setReturnDate(LocalDate.now());

            boolean overdue = LocalDate.now().isAfter(loan.getDueDate());

            Book book = loan.getBook();
            book.setAvailableCopies(book.getAvailableCopies() + 1);

            bookRepository.save(book);
            BookLoans saved = bookLoansRepository.save(loan);

            metricsService.recordBookReturned(overdue);
            metricsService.decrementActiveReaders();

            return bookLoansMapper.toDto(saved);

        } finally {
            metricsService.recordReturnTime(sample);
        }
    }

    @Recover
    public BookLoanDto recoverReturnBook(Exception  ex, Long loanId) {

        log.error(">>> RETURN RECOVER <<<");
        log.error("TYPE: {}", ex.getClass().getName());
        log.error("MESSAGE: {}", ex.getMessage(), ex);

        throw new IllegalStateException("Ошибка БД при возврате книги", ex);
    }



    @Transactional(readOnly = true)
    public Page<BookLoanDto> getReaderHistory(Long readerId, Pageable pageable) {

        if (!readerRepository.existsById(readerId)) {
            throw new ResourceNotFoundException("Читатель", "id", readerId);
        }

        return bookLoansRepository
                .findByReaderIdOrderByBorrowDateDesc(readerId, pageable)
                .map(bookLoansMapper::toDto);
    }

    @Transactional(readOnly = true)
    public Page<OverdueLoanDto> getOverdueLoans(Pageable pageable) {

        return bookLoansRepository
                .findOverdueBorrows(LocalDate.now(), pageable)
                .map(bookLoansMapper::toOverdueDto);
    }

    @Transactional(readOnly = true)
    public int getActiveReadersCount() {

        List<BookLoans> loans =
                bookLoansRepository.findByReturnDateIsNullAndDueDateBefore(LocalDate.now().plusYears(100));

        return (int) loans.stream()
                .map(l -> l.getReader().getId())
                .distinct()
                .count();
    }

    @Transactional(readOnly = true)
    public int getOverdueCount() {

        return bookLoansRepository
                .countByReturnDateIsNullAndDueDateBefore(LocalDate.now());
    }

    public Page<BookLoanDto> searchLoans(Long readerId,
                                         Long bookId,
                                         Boolean returned,
                                         Boolean overdue,
                                         Pageable pageable) {

        Specification<BookLoans> spec = Specification
                .where(BookLoansSpecification.hasReaderId(readerId))
                .and(BookLoansSpecification.hasBookId(bookId))
                .and(BookLoansSpecification.isReturned(returned))
                .and(BookLoansSpecification.isOverdue(overdue));

        return bookLoansRepository.findAll(spec, pageable)
                .map(bookLoansMapper::toDto);
    }



}