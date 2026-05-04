// File: src/main/java/com/library/library_management_system/mapper/BookLoansMapper.java
package com.library.library_management_system.mapper;

import com.library.library_management_system.dto.BookLoanDto;
import com.library.library_management_system.dto.OverdueLoanDto;
import com.library.library_management_system.model.BookLoans;
import org.springframework.stereotype.Component;

@Component
public class BookLoansMapper {

    /**
     * Преобразует сущность BookLoans в основной DTO BookLoanDto.
     */
    public BookLoanDto toDto(BookLoans loan) {
        BookLoanDto dto = new BookLoanDto();
        dto.setId(loan.getId());
        dto.setBookId(loan.getBook().getId());
        dto.setBookTitle(loan.getBook().getTitle());
        dto.setReaderId(loan.getReader().getId());
        dto.setReaderFullName(loan.getReader().getFirstName() + " " + loan.getReader().getLastName());
        dto.setBorrowDate(loan.getBorrowDate());
        dto.setDueDate(loan.getDueDate());
        dto.setReturnDate(loan.getReturnDate());
        return dto;
    }

    /**
     * Преобразует сущность BookLoans в специальный DTO для должников OverdueLoanDto.
     */
    public OverdueLoanDto toOverdueDto(BookLoans loan) {
        OverdueLoanDto dto = new OverdueLoanDto();
        dto.setLoanId(loan.getId());

        // Заполняем данными читателя
        dto.setReaderId(loan.getReader().getId());
        dto.setReaderFirstName(loan.getReader().getFirstName());
        dto.setReaderLastName(loan.getReader().getLastName());
        dto.setReaderEmail(loan.getReader().getEmail());
        dto.setReaderPhoneNumber(loan.getReader().getPhoneNumber());

        // Заполняем данными книги
        dto.setBookId(loan.getBook().getId());
        dto.setBookTitle(loan.getBook().getTitle());
        dto.setBookIsbn(loan.getBook().getIsbn()); // ISBN может быть полезен для поиска

        // Заполняем датами
        dto.setBorrowDate(loan.getBorrowDate());
        dto.setDueDate(loan.getDueDate());

        return dto;
    }
}