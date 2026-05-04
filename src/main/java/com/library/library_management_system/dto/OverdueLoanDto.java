// File: src/main/java/com/library/library_management_system/dto/OverdueLoanDto.java
package com.library.library_management_system.dto;

import lombok.Data;
import java.time.LocalDate;

/**
 * DTO для отображения информации о должнике и просроченной книге.
 */
@Data
public class OverdueLoanDto {
    private Long loanId; // ID самой записи о выдаче

    // Информация о читателе-должнике
    private Long readerId;
    private String readerFirstName;
    private String readerLastName;
    private String readerEmail;
    private String readerPhoneNumber;

    // Информация о просроченной книге
    private Long bookId;
    private String bookTitle;
    private String bookIsbn;

    // Даты
    private LocalDate borrowDate;
    private LocalDate dueDate; // Дата, до которой нужно было вернуть
}