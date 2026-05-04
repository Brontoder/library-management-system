package com.library.library_management_system.model;

import jakarta.persistence.*;
import lombok.Data;

// @Data: Аннотация из Lombok. Автоматически создает геттеры, сеттеры, toString(), equals() и hashCode().
@Data
// @Entity: Говорит Spring, что этот класс является сущностью, которую нужно сохранять в базу данных.
@Entity
/*
 * @Table: Указывает на таблицу "books".
        * Внутри мы добавляем аннотацию @Index для полей, по которым будем часто искать или фильтровать.
        * Это не меняет логику приложения, но значительно ускоряет запросы к базе данных.
 */
        @Table(name = "books", indexes = {
                @Index(name = "idx_book_title", columnList = "title"),       // Индекс для поиска по названию
                @Index(name = "idx_book_author", columnList = "author"),     // Индекс для поиска по автору
                @Index(name = "idx_book_publication_year", columnList = "publication_year") // Индекс для фильтрации по году
        })
public class Book {

    // @Id: Помечает это поле как первичный ключ (уникальный идентификатор) для таблицы.
    @Id
    // @GeneratedValue: Указывает, что значение ID будет генерироваться автоматически базой данных.
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // @Column: Позволяет настроить колонку в БД. nullable = false означает, что поле не может быть пустым.
    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String author;

    // unique = true гарантирует, что в таблице не будет двух книг с одинаковым ISBN.
    // И автоматически создают индекс для любой колонки, на которую наложено ограничение уникальности (UNIQUE constraint)
    @Column(nullable = false, unique = true)
    private String isbn;

    // name = "..." позволяет задать имя колонки в БД, отличное от имени поля в классе (publication_year вместо publicationYear).
    @Column(name = "publication_year")
    private int publicationYear;

    @Column(name = "total_copies")
    private int totalCopies;

    //Нужен ли индекс для available_copies? Это зависит от частоты использования.
    @Column(name = "available_copies")
    private int availableCopies;
}