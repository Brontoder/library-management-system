package com.library.library_management_system.service;

import com.library.library_management_system.dto.LibraryStatsDto;
import com.library.library_management_system.repository.BookRepository;
import com.library.library_management_system.repository.ReaderRepository;
import com.library.library_management_system.repository.BookLoansRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StatisticsService {
    private final BookRepository bookRepository;
    private final ReaderRepository readerRepository;
    private final BookLoansRepository bookLoanRepository;


    public LibraryStatsDto getStats() {
        LibraryStatsDto dto = new LibraryStatsDto();
        dto.setTotalBooks(bookRepository.count());
        dto.setTotalReaders(readerRepository.count());
        dto.setActiveLoans(bookLoanRepository.countByReturnDateIsNull());
        return dto;
    }
}


