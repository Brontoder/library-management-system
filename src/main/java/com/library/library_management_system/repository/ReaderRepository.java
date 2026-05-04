package com.library.library_management_system.repository;

import com.library.library_management_system.model.Reader;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReaderRepository extends JpaRepository<Reader, Long>, JpaSpecificationExecutor<Reader> {

    // 1. CRUD-операции - УЖЕ ВСТРОЕНЫ!
    // JpaRepository<Book, Long> автоматически предоставляет нам:
    // - save(Book book)        -> Create / Update
    // - findById(Long id)      -> Read
    // - findAll()              -> Read all
    // - deleteById(Long id)    -> Delete
    // Нам не нужно их объявлять. Они просто есть.
    // Метод для поиска по email
    Optional<Reader> findByEmail(String email);

    // Метод для поиска по номеру телефона
    Optional<Reader> findByPhoneNumber(String phoneNumber);

}