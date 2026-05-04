package com.library.library_management_system.repository;

import com.library.library_management_system.model.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookRepository extends JpaRepository<Book, Long>,JpaSpecificationExecutor<Book> {

    // 1. CRUD-операции - УЖЕ ВСТРОЕНЫ!
    // JpaRepository<Book, Long> автоматически предоставляет нам:
    // - save(Book book)        -> Create / Update
    // - findById(Long id)      -> Read
    // - findAll()              -> Read all
    // - deleteById(Long id)    -> Delete
    // Нам не нужно их объявлять. Они просто есть.

    // 2. Поиск по уникальному полю ISBN
    // Это мы уже сделали. Важно для проверок перед добавлением новой книги.
    Optional<Book> findByIsbn(String isbn);

    // 3. Поиск по названию
    // Нам нужен не точный поиск, а поиск по части строки, без учета регистра.
    // 'Containing' -> генерирует SQL с оператором LIKE '%...%'
    // 'IgnoreCase' -> генерирует SQL с функциями LOWER() или ILIKE (в зависимости от СУБД)
    List<Book> findByTitleContainingIgnoreCase(String titleKeyword);

    // 4. Поиск по автору
    // Логика та же, что и с названием.
    List<Book> findByAuthorContainingIgnoreCase(String authorKeyword);

    // 5. Фильтрация по году издания
    // Нам может понадобиться искать книги, изданные в определенном диапазоне.
    // 'Between' -> генерирует SQL с оператором BETWEEN ? AND ?
    List<Book> findByPublicationYearBetween(int startYear, int endYear);

    // 6. Фильтрация по доступности
    // 'availableCopies > 0' означает, что книга доступна для выдачи.
    // 'GreaterThan' -> генерирует SQL с оператором >
    List<Book> findByAvailableCopiesGreaterThan(int count);

    // 7. КОМБИНИРОВАННЫЙ ПОИСК (Самый мощный вариант)
    // Когда нам нужно фильтровать сразу по нескольким параметрам,
    // создавать метод вроде findByTitleAndAuthorAndYear... становится громоздко.
    // Здесь лучше использовать аннотацию @Query с языком JPQL (Java Persistence Query Language).
    // Он очень похож на SQL, но работает с объектами и полями Java, а не с таблицами и колонками.


    // заменяем на спецификацию. Этого достаточно

// public interface BookRepository extends JpaRepository<Book, Long>, JpaSpecificationExecutor<Book>
   /*
    @Query("SELECT b FROM Book b WHERE " +
            "(:title IS NULL OR lower(b.title) LIKE lower(concat('%', :title, '%'))) AND " +
            "(:author IS NULL OR lower(b.author) LIKE lower(concat('%', :author, '%'))) AND " +
            "(:startYear IS NULL OR b.publicationYear >= :startYear) AND " +
            "(:endYear IS NULL OR b.publicationYear <= :endYear) AND " +
            "(:isAvailable IS NULL OR (:isAvailable = true AND b.availableCopies > 0) OR (:isAvailable = false AND b.availableCopies = 0))")
    Page<Book> searchBooks(
            @Param("title") String title,
            @Param("author") String author,
            @Param("startYear") Integer startYear,
            @Param("endYear") Integer endYear,
            @Param("isAvailable") Boolean isAvailable,
            Pageable pageable
    );
    */

}