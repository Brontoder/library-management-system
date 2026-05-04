package com.library.library_management_system.service;

import com.library.library_management_system.annotation.Auditable;
import com.library.library_management_system.annotation.MonitorPerformance;
import com.library.library_management_system.dto.CreateOrUpdateReaderDto;
import com.library.library_management_system.dto.ReaderDto;
import com.library.library_management_system.exception.ResourceNotFoundException;
import com.library.library_management_system.mapper.ReaderMapper;
import com.library.library_management_system.model.Reader;
import com.library.library_management_system.repository.ReaderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import static specification.ReaderSpecification.*;

@Service
@RequiredArgsConstructor
public class ReaderService {

    private final ReaderRepository readerRepository;
    private final ReaderMapper readerMapper;

    /**
     * Создание нового читателя.
     * Критичная операция - регистрация пользователя в системе.
     */
    @Transactional
    @Auditable(
            action = "CREATE_READER",
            description = "Регистрация нового читателя"
    )
    @MonitorPerformance(
            operation = "CREATE_READER",
            thresholdMs = 1000,
            critical = true  // Критичная операция!
    )
    public ReaderDto createReader(CreateOrUpdateReaderDto createDto) {
        // Проверка на уникальность email и телефона перед сохранением
        if (readerRepository.findByEmail(createDto.getEmail()).isPresent()) {
            throw new DataIntegrityViolationException("Читатель с email '" + createDto.getEmail() + "' уже существует.");
        }
        if (readerRepository.findByPhoneNumber(createDto.getPhoneNumber()).isPresent()) {
            throw new DataIntegrityViolationException("Читатель с номером телефона '" + createDto.getPhoneNumber() + "' уже существует.");
        }

        Reader newReader = readerMapper.toEntity(createDto);
        Reader savedReader = readerRepository.save(newReader);
        return readerMapper.toDto(savedReader);
    }

    /**
     * Получение всех читателей.
     * Потенциально медленная операция при большом количестве читателей.
     */
    @Transactional(readOnly = true)
    @MonitorPerformance(
            operation = "GET_ALL_READERS",
            thresholdMs = 500,
            critical = false
    )
    public Page<ReaderDto> getAllReaders(Pageable pageable) {
        return readerRepository.findAll(pageable)
                .map(readerMapper::toDto);
    }

    /**
     * Получение читателя по ID.
     * Частая операция, требует быстрого выполнения.
     */
    @Transactional(readOnly = true)
    @MonitorPerformance(
            operation = "GET_READER_BY_ID",
            thresholdMs = 200,
            critical = false
    )
    public ReaderDto getReaderById(Long id) {
        Reader reader = readerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Читатель", "id", id));
        return readerMapper.toDto(reader);
    }

    /**
     * Обновление данных читателя.
     * Критичная операция с проверкой уникальности данных.
     */
    @Transactional
    @Auditable(
            action = "UPDATE_READER",
            description = "Обновление данных читателя"
    )
    @MonitorPerformance(
            operation = "UPDATE_READER",
            thresholdMs = 1000,
            critical = true
    )
    public ReaderDto updateReader(Long id, CreateOrUpdateReaderDto updateDto) {
        Reader existingReader = readerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Читатель", "id", id));

        // Проверяем, не пытается ли пользователь изменить email/телефон на уже существующий у другого пользователя
        readerRepository.findByEmail(updateDto.getEmail()).ifPresent(foundReader -> {
            if (!foundReader.getId().equals(id)) {
                throw new DataIntegrityViolationException("Email '" + updateDto.getEmail() + "' уже занят другим читателем.");
            }
        });

        readerRepository.findByPhoneNumber(updateDto.getPhoneNumber()).ifPresent(foundReader -> {
            if (!foundReader.getId().equals(id)) {
                throw new DataIntegrityViolationException("Номер телефона '" + updateDto.getPhoneNumber() + "' уже занят другим читателем.");
            }
        });

        readerMapper.updateEntityFromDto(existingReader, updateDto);
        Reader updatedReader = readerRepository.save(existingReader);
        return readerMapper.toDto(updatedReader);
    }

    /**
     * Удаление читателя по ID.
     * Критичная операция - необратимое удаление данных.
     */
    @Transactional
    @Auditable(
            action = "DELETE_READER",
            description = "Удаление читателя из системы"
    )
    @MonitorPerformance(
            operation = "DELETE_READER",
            thresholdMs = 1000,
            critical = true
    )
    public void deleteReader(Long id) {
        if (!readerRepository.existsById(id)) {
            throw new ResourceNotFoundException("Читатель", "id", id);
        }
        // Здесь можно добавить проверку, есть ли у читателя невозвращенные книги,
        // прежде чем его удалять.
        readerRepository.deleteById(id);
    }

    /**
     * Поиск читателей по части имени или фамилии (упрощенный вариант)
     */
    @Transactional(readOnly = true)
    public Page<ReaderDto> searchReaders(
            String firstName,
            String lastName,
            String fullName,
            String email,
            String phoneNumber,
            LocalDateTime registeredFrom,
            LocalDateTime registeredTo,
            Pageable pageable
    ) {
        Specification<Reader> spec = Specification
                .where(hasFirstName(firstName))
                .and(hasLastName(lastName))
                .and(searchByFullName(fullName))
                .and(hasEmail(email))
                .and(hasPhoneNumber(phoneNumber))
                .and(registeredBetween(registeredFrom, registeredTo));

        return readerRepository.findAll(spec, pageable)
                .map(readerMapper::toDto);
    }
}