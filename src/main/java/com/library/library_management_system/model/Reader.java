package com.library.library_management_system.model;

import com.library.library_management_system.annotation.Sensitive;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

// @Data: Аннотация из Lombok. Создает геттеры, сеттеры, toString() и т.д.
@Data
// @Entity: Этот класс является сущностью для базы данных.
@Entity
// @Table: Сущность будет храниться в таблице "readers".
@Table(name = "readers")
public class Reader {

    // @Id: Первичный ключ.
    @Id
    // @GeneratedValue: ID генерируется автоматически базой данных.
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // @NotBlank: Поле не должно быть пустым или содержать только пробелы.
    // @Size: Задаем минимальную и максимальную длину имени.
    @NotBlank(message = "Имя не может быть пустым")
    @Size(min = 2, max = 50, message = "Имя должно содержать от 2 до 50 символов")
    @Column(name = "first_name", nullable = false)
    private String firstName;

    @NotBlank(message = "Фамилия не может быть пустой")
    @Size(min = 2, max = 50, message = "Фамилия должна содержать от 2 до 50 символов")
    @Column(name = "last_name", nullable = false)
    private String lastName;

    // @Email: Проверяет, что строка соответствует формату email-адреса.
    @Sensitive(type = Sensitive.MaskType.PARTIAL)
    @NotBlank(message = "Email не может быть пустым")
    @Email(message = "Неверный формат email адреса")
    @Column(nullable = false, unique = true)
    private String email;

    // @Pattern: Проверяет соответствие строки регулярному выражению.
    // Это выражение допускает номера в форматах +79998887766, 89998887766.
    @Sensitive(type = Sensitive.MaskType.PARTIAL)
    @Pattern(regexp = "^(\\+7|8)\\d{10}$", message = "Неверный формат номера телефона")
    @Column(name = "phone_number", nullable = false, unique = true)
    private String phoneNumber;

    // @CreationTimestamp: Автоматически устанавливает текущую дату и время при создании записи.
    @CreationTimestamp
    @Column(name = "registration_date", nullable = false, updatable = false)
    private LocalDateTime registrationDate;
}