// File: src/main/java/com/library/library_management_system/dto/BookLoanDto.java
package com.library.library_management_system.dto;

import lombok.Data;
import java.time.LocalDate;

/**
 * DTO для отображения информации о факте выдачи/возврата книги.
 */
@Data
public class BookLoanDto {
    private Long id;
    private Long bookId;
    private String bookTitle;
    private Long readerId;
    private String readerFullName;
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private LocalDate returnDate; // Будет null, если книга не возвращена
}