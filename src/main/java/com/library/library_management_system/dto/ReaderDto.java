package com.library.library_management_system.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * DTO для отображения информации о читателе.
 * Отправляется клиенту как ответ на запрос.
 */
@Data // Идеально для DTO: дает геттеры, сеттеры, toString, equals/hashCode
public class ReaderDto {

    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private LocalDateTime registrationDate;

}