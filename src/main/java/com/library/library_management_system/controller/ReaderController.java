// File: src/main/java/com/library/library_management_system/controller/ReaderController.java
package com.library.library_management_system.controller;

import com.library.library_management_system.dto.CreateOrUpdateReaderDto;
import com.library.library_management_system.dto.ReaderDto;
import com.library.library_management_system.service.ReaderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/readers") // Базовый URL для читателей
@RequiredArgsConstructor
public class ReaderController {

    private final ReaderService readerService;

    // POST /api/readers
    @PostMapping
    public ResponseEntity<ReaderDto> createReader(@Valid @RequestBody CreateOrUpdateReaderDto createDto) {
        ReaderDto createdReader = readerService.createReader(createDto);
        return new ResponseEntity<>(createdReader, HttpStatus.CREATED);
    }

    // GET /api/readers
    @GetMapping
    public ResponseEntity<Page<ReaderDto>> getAllReaders(
            @PageableDefault(
                    page = 0,
                    size = 10,
                    sort = "lastName",
                    direction = Sort.Direction.DESC
            )Pageable pageable) {
        Page<ReaderDto> readers = readerService.getAllReaders(pageable);
        return ResponseEntity.ok(readers);
    }

    // GET /api/readers/{id}
    @GetMapping("/{id}")
    public ResponseEntity<ReaderDto> getReaderById(@PathVariable Long id) {
        ReaderDto reader = readerService.getReaderById(id);
        return ResponseEntity.ok(reader);
    }

    // PUT /api/readers/{id}
    @PutMapping("/{id}")
    public ResponseEntity<ReaderDto> updateReader(@PathVariable Long id, @Valid @RequestBody CreateOrUpdateReaderDto updateDto) {
        ReaderDto updatedReader = readerService.updateReader(id, updateDto);
        return ResponseEntity.ok(updatedReader);
    }

    // DELETE /api/readers/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReader(@PathVariable Long id) {
        readerService.deleteReader(id);
        return ResponseEntity.noContent().build();
    }
    // SEARCH /api/readers/search
    @GetMapping("/search")
    public Page<ReaderDto> searchReaders(
            @RequestParam(required = false) String firstName,
            @RequestParam(required = false) String lastName,
            @RequestParam(required = false) String fullName,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String phoneNumber,
            @RequestParam(required = false) LocalDateTime registeredFrom,
            @RequestParam(required = false) LocalDateTime registeredTo,
            Pageable pageable
    ) {
        return readerService.searchReaders(
                firstName, lastName, fullName, email, phoneNumber,
                registeredFrom, registeredTo, pageable
        );
    }
}