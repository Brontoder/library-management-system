package com.library.library_management_system.service;

import com.library.library_management_system.annotation.Auditable;
import com.library.library_management_system.annotation.MonitorPerformance;
import com.library.library_management_system.dto.BookDto;
import com.library.library_management_system.dto.CreateOrUpdateBookDto;
import com.library.library_management_system.exception.DuplicateResourceException;
import com.library.library_management_system.exception.ResourceNotFoundException;
import com.library.library_management_system.mapper.BookMapper;
import com.library.library_management_system.model.Book;
import com.library.library_management_system.repository.BookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import specification.BookSpecification;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class BookService {

    private final BookRepository bookRepository;
    private final BookMapper bookMapper;

    @Autowired
    public BookService(BookRepository bookRepository, BookMapper bookMapper) {
        this.bookRepository = bookRepository;
        this.bookMapper = bookMapper;
    }

    /**
     * Создает новую книгу на основе DTO.
     * Возвращает DTO созданной книги.
     * Критичная операция - требует мониторинга.
     */
    @Transactional
    @Auditable(
            action = "CREATE_BOOK",
            description = "Добавление новой книги в библиотеку"
    )
    @MonitorPerformance(
            operation = "CREATE_BOOK",
            thresholdMs = 1000,
            critical = true  // Критичная операция!
    )
    public BookDto createBook(CreateOrUpdateBookDto createDto) {
        // Проверяем уникальность ISBN перед преобразованием в сущность
        if (bookRepository.findByIsbn(createDto.getIsbn()).isPresent()) {
            throw new DuplicateResourceException("Книга с ISBN " + createDto.getIsbn() + " уже существует.");
        }

        Book newBook = bookMapper.toEntity(createDto);

        // Бизнес-правило: при создании книги все копии доступны.
        newBook.setAvailableCopies(newBook.getTotalCopies());

        Book savedBook = bookRepository.save(newBook);

        return bookMapper.toDto(savedBook);
    }

    /**
     * Находит книгу по ID и возвращает ее в виде DTO.
     * Некритичная, но частая операция - мониторим с низким порогом.
     */
    @Transactional(readOnly = true)
    @MonitorPerformance(
            operation = "GET_BOOK_BY_ID",
            thresholdMs = 200,
            critical = false
    )
    public BookDto getBookById(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Книга", "id", id));
        return bookMapper.toDto(book);
    }

    /**
     * Возвращает список всех книг в виде DTO.
     * Потенциально медленная операция при большом количестве книг.
     */
    @Transactional(readOnly = true)
    @MonitorPerformance(
            operation = "GET_ALL_BOOKS",
            thresholdMs = 500,
            critical = false
    )
    public Page<BookDto> getAllBooks(Pageable pageable) {
        return bookRepository.findAll(pageable)
                .map(bookMapper::toDto);
    }

    /**
     * Обновляет данные книги на основе DTO.
     * Возвращает DTO обновленной книги.
     * Критичная операция с бизнес-логикой.
     */
    @Transactional
    @Auditable(
            action = "UPDATE_BOOK",
            description = "Обновление информации о книге"
    )
    @MonitorPerformance(
            operation = "UPDATE_BOOK",
            thresholdMs = 1000,
            critical = true
    )
    public BookDto updateBook(Long id, CreateOrUpdateBookDto bookDetailsDto) {
        Book existingBook = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Книга", "id", id));

        int borrowedCopies = existingBook.getTotalCopies() - existingBook.getAvailableCopies();

        if (bookDetailsDto.getTotalCopies() < borrowedCopies) {
            throw new IllegalStateException("Нельзя установить общее количество копий ("
                    + bookDetailsDto.getTotalCopies() + ") меньше, чем уже выдано на руки ("+ borrowedCopies +").");
        }

        // Обновляем поля сущности из DTO
        bookMapper.updateEntityFromDto(existingBook, bookDetailsDto);

        // Пересчитываем доступные копии
        existingBook.setAvailableCopies(existingBook.getTotalCopies() - borrowedCopies);

        Book updatedBook = bookRepository.save(existingBook);

        return bookMapper.toDto(updatedBook);
    }

    /**
     * Удаляет книгу по ID.
     * Критичная операция с проверкой бизнес-правил.
     */
    @Transactional
    @Auditable(
            action = "DELETE_BOOK",
            description = "Удаление книги из библиотеки"
    )
    @MonitorPerformance(
            operation = "DELETE_BOOK",
            thresholdMs = 1000,
            critical = true
    )
    public void deleteBook(Long id) {
        Book bookToDelete = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Книга", "id", id));

        if (bookToDelete.getAvailableCopies() < bookToDelete.getTotalCopies()) {
            int borrowedCount = bookToDelete.getTotalCopies() - bookToDelete.getAvailableCopies();
            throw new IllegalStateException("Нельзя удалить книгу '" + bookToDelete.getTitle() +
                    "', так как " + borrowedCount + " экз. находится на руках у читателей.");
        }

        bookRepository.delete(bookToDelete);
    }

    /**
     * Выполняет поиск по критериям и возвращает список DTO.
     * Потенциально медленная операция - требует мониторинга.
     */
    @Transactional(readOnly = true)
    @MonitorPerformance(
            operation = "SEARCH_BOOKS",
            thresholdMs = 800,
            critical = false
    )

    /* Переделываем под спецификацию

    public Page<BookDto> searchBooks(String title, String author, Integer startYear,
                                     Integer endYear, Boolean isAvailable, Pageable pageable) {
        return bookRepository.searchBooks(title, author, startYear, endYear, isAvailable, pageable)
                .map(bookMapper::toDto);
    }
    */
    public Page<BookDto> searchBooks(String title,
                                     String author,
                                     Integer startYear,
                                     Integer endYear,
                                     Boolean isAvailable,
                                     Pageable pageable) {
        Specification<Book> spec = Specification
                .where(BookSpecification.hasTitle(title))
                .and(BookSpecification.hasAuthor(author))
                .and(BookSpecification.publicationYearAfter(startYear))
                .and(BookSpecification.publicationYearBefore(endYear))
                .and(BookSpecification.isAvailable(isAvailable));
        return bookRepository.findAll(spec, pageable)
                .map(bookMapper::toDto);
    }
}