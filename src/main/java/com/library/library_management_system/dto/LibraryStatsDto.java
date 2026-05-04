package com.library.library_management_system.dto;

import lombok.Data;

@Data
public class LibraryStatsDto {
    private long totalBooks;
    private long totalReaders;
    private long activeLoans;


}
