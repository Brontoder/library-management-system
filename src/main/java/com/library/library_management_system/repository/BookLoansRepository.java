package com.library.library_management_system.repository;

import com.library.library_management_system.model.BookLoans;
import com.library.library_management_system.model.Reader;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface BookLoansRepository extends JpaRepository<BookLoans, Long>, JpaSpecificationExecutor<BookLoans> {

    // 1. Выдача и возврат книги (это задачи Сервиса, который будет использовать `save()`)
    // Репозиторий для этого не требует специальных методов.

    // 2. Просмотр истории выданных книг для читателя
    // Spring Data сам поймет этот метод: "Найти все записи по объекту Читатель"
    List<BookLoans> findByReader(Reader reader);

    // Можно сделать то же самое по ID читателя, отсортировав по дате выдачи для красоты
    Page<BookLoans> findByReaderIdOrderByBorrowDateDesc(Long readerId, Pageable pageable);


    // 3. Список должников (самый интересный метод!)
    // Нам нужны записи, где книга ЕЩЕ НЕ возвращена (returnDate is NULL)
    // И где срок возврата (dueDate) УЖЕ прошел (меньше сегодняшней даты)
    //
    // JPQL-запрос для большей наглядности и контроля:
    @Query("SELECT br FROM BookLoans br WHERE br.returnDate IS NULL AND br.dueDate < :currentDate")
    Page<BookLoans> findOverdueBorrows(LocalDate currentDate, Pageable pageable);

    // Альтернатива с помощью именования методов (работает так же):
    List<BookLoans> findByReturnDateIsNullAndDueDateBefore(LocalDate currentDate);

    int countByReturnDateIsNullAndDueDateBefore(LocalDate currentDate);


    // Бонусный, но очень полезный метод:
    // Найти активную (невозвращенную) запись о выдаче для конкретной книги.
    // Это нужно, чтобы проверить, не выдана ли книга уже кому-то другому.
    boolean existsByBookIdAndReturnDateIsNull(Long bookId);

    // Статистика
    long countByReturnDateIsNull();

}