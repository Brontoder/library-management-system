package com.library.library_management_system.mapper;

// File: src/main/java/com/library/library_management_system/mapper/BookMapper.java
import com.library.library_management_system.dto.BookDto;
import com.library.library_management_system.dto.CreateOrUpdateBookDto;
import com.library.library_management_system.model.Book;
import org.springframework.stereotype.Component;

@Component
public class BookMapper {

    /**
     * Преобразует сущность Book в BookDto для отправки клиенту.
     */
    public BookDto toDto(Book book) {
        BookDto dto = new BookDto();
        dto.setId(book.getId());
        dto.setTitle(book.getTitle());
        dto.setAuthor(book.getAuthor());
        dto.setIsbn(book.getIsbn());
        dto.setPublicationYear(book.getPublicationYear());
        dto.setAvailable(book.getAvailableCopies() > 0);
        return dto;
    }

    /**
     * Преобразует CreateOrUpdateBookDto в новую сущность Book для сохранения.
     */
    public Book toEntity(CreateOrUpdateBookDto dto) {
        Book book = new Book();
        book.setTitle(dto.getTitle());
        book.setAuthor(dto.getAuthor());
        book.setIsbn(dto.getIsbn());
        book.setPublicationYear(dto.getPublicationYear());
        book.setTotalCopies(dto.getTotalCopies());
        // availableCopies будет установлено в бизнес-логике сервиса
        return book;
    }

    /**
     * Обновляет существующую сущность Book данными из DTO.
     */
    public void updateEntityFromDto(Book book, CreateOrUpdateBookDto dto) {
        book.setTitle(dto.getTitle());
        book.setAuthor(dto.getAuthor());
        book.setIsbn(dto.getIsbn());
        book.setPublicationYear(dto.getPublicationYear());
        book.setTotalCopies(dto.getTotalCopies());
    }
}
