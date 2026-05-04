package com.library.library_management_system.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class BorrowRequestDto {

    @NotNull(message = "Book ID must not be null")
    private Long bookId;

    @NotNull(message = "Reader ID must not be null")
    private Long readerId;

    @NotNull(message = "Due date must not be null")
    @Future(message = "Due date must be in the future")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dueDate;
}