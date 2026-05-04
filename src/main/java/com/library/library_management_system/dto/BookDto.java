package com.library.library_management_system.dto;

import lombok.Data;

// Этот DTO мы будем возвращать клиенту. Он содержит вычисляемое поле isAvailable.
@Data
public class BookDto {
    private Long id;
    private String title;
    private String author;
    private String isbn;
    private int publicationYear;
    private boolean isAvailable; // Скрываем детали о total/available copies

    // геттеры и сеттеры
}


