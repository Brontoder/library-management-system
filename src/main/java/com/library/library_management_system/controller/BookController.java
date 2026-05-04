// File: src/main/java/com/library/library_management_system/controller/BookController.java
package com.library.library_management_system.controller;

import com.library.library_management_system.dto.BookDto;
import com.library.library_management_system.dto.CreateOrUpdateBookDto;
import com.library.library_management_system.service.BookService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController // Объявляет класс как REST контроллер
@RequestMapping("/api/books") // Базовый URL для всех эндпоинтов в этом контроллере
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    // POST /api/books
    @PostMapping
    public ResponseEntity<BookDto> createBook(@Valid @RequestBody CreateOrUpdateBookDto createDto) {
        BookDto createdBook = bookService.createBook(createDto);
        return new ResponseEntity<>(createdBook, HttpStatus.CREATED); // Ответ 201 Created
    }

    // GET /api/books/{id}
    @GetMapping("/{id}")
    public ResponseEntity<BookDto> getBookById(@PathVariable Long id) {
        BookDto book = bookService.getBookById(id);
        return ResponseEntity.ok(book); // Ответ 200 OK
    }

    // GET /api/books
    //В контроллере сортировки "не видно" — она внутри Pageable
    //Она приходит из HTTP-запроса
    //Ты просто прокидываешь её дальше
    @GetMapping
    public ResponseEntity<Page<BookDto>> getAllBooks(
            @PageableDefault(
                    page = 0,
                    size = 10,
                    sort = "title",
                    direction = Sort.Direction.ASC
            ) Pageable pageable) {
        Page<BookDto> books = bookService.getAllBooks(pageable);
        return ResponseEntity.ok(books);
    }

    // PUT /api/books/{id}
    @PutMapping("/{id}")
    public ResponseEntity<BookDto> updateBook(@PathVariable Long id, @Valid @RequestBody CreateOrUpdateBookDto updateDto) {
        BookDto updatedBook = bookService.updateBook(id, updateDto);
        return ResponseEntity.ok(updatedBook);
    }

    // DELETE /api/books/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
        bookService.deleteBook(id);
        return ResponseEntity.noContent().build(); // Ответ 204 No Content
    }

    // GET /api/books/search?title=...&author=...
    @GetMapping("/search")
    public ResponseEntity<Page<BookDto>> searchBooks(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String author,
            @RequestParam(required = false) Integer startYear,
            @RequestParam(required = false) Integer endYear,
            @RequestParam(required = false) Boolean isAvailable,
            @PageableDefault(
                page = 0,
                size = 10,
                sort = "title",
                direction = Sort.Direction.ASC
            ) Pageable pageable
    ) {
        Page<BookDto> books = bookService.searchBooks(title, author, startYear, endYear, isAvailable, pageable);
        return ResponseEntity.ok(books);
    }
}