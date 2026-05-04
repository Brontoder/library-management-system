package com.library.library_management_system.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "borrowing_records", indexes = {
        // Индекс для быстрого поиска всех записей по одному читателю (для истории)
        @Index(name = "idx_borrowing_record_reader_id", columnList = "reader_id"),
        // Композитный индекс для быстрого поиска должников:
        // ищем записи, где дата возврата пуста (книга на руках) и срок уже прошел.
        @Index(name = "idx_borrowing_record_overdue", columnList = "return_date, due_date")
})
public class BookLoans {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /*
     * @ManyToOne: Указывает на связь "многие-к-одному".
     * Множество записей о выдаче могут ссылаться на одного читателя.
     * fetch = FetchType.LAZY: Важная оптимизация! Данные о читателе не будут
     * загружаться из БД до тех пор, пока мы к ним не обратимся напрямую.
     * Это предотвращает загрузку лишних данных.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    // @JoinColumn: Указывает на колонку-внешний ключ, которая связывает таблицы.
    // nullable = false: Запись о выдаче ОБЯЗАТЕЛЬНО должна иметь читателя.
    @JoinColumn(name = "reader_id", nullable = false)
    private Reader reader;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    // Дата, когда книга была фактически выдана. Не может быть пустой.
    @Column(name = "borrow_date", nullable = false)
    private LocalDate borrowDate;

    // Срок, до которого книгу необходимо вернуть. Не может быть пустым.
    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    /*
     * Ключевое поле! Дата, когда книгу фактически вернули.
     * Оно НАМЕРЕННО может быть NULL.
     * Если returnDate == null, значит книга все еще на руках у читателя.
     * Если returnDate имеет значение, значит книга возвращена.
     * Это поле и определяет "статус" выдачи.
     */
    @Column(name = "return_date")
    private LocalDate returnDate;
}