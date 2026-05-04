package com.library.library_management_system.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import java.time.LocalDate; // импортируем для проверки года

// Этот DTO мы будем принимать от клиента для создания или обновления книги.
// В нем нет id (т.к. он генерируется или приходит в URL) и вычисляемых полей.
@Data
public class CreateOrUpdateBookDto {

    /**
     * Название книги.
     * @NotBlank гарантирует, что поле не будет null и не будет состоять только из пробелов.
     */
    @NotBlank(message = "Название книги не может быть пустым.")
    private String title;

    /**
     * Автор книги.
     * @NotBlank гарантирует, что поле не будет null и не будет состоять только из пробелов.
     */
    @NotBlank(message = "Автор не может быть пустым.")
    private String author;

    /**
     * ISBN книги.
     * @Pattern с регулярным выражением проверяет, что строка содержит ровно 10 или 13 цифр.
     */
    @NotBlank(message = "ISBN не может быть пустым.")
    @Pattern(regexp = "^(\\d{10}|\\d{13})$", message = "ISBN должен состоять из 10 или 13 цифр.")
    private String isbn;

    /**
     * Год публикации.
     * @NotNull гарантирует, что поле не null.
     * @Min(1) чтобы избежать нулевых или отрицательных значений.
     */
    @NotNull(message = "Год публикации не может быть пустым.")
    @Min(value = 1, message = "Год публикации должен быть положительным числом.")
    private Integer publicationYear; // Заменил int на Integer, чтобы @NotNull работал корректно

    /**
     * Общее количество копий.
     * @Min(0) позволяет указать, что книг пока нет в наличии, но не позволяет указать отрицательное число.
     */
    @NotNull(message = "Общее количество копий не может быть пустым.")
    @Min(value = 0, message = "Общее количество копий не может быть отрицательным.")
    private Integer totalCopies; // Заменил int на Integer
}