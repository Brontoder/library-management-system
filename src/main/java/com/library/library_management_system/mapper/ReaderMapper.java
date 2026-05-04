package com.library.library_management_system.mapper;

import com.library.library_management_system.dto.CreateOrUpdateReaderDto;
import com.library.library_management_system.dto.ReaderDto;
import com.library.library_management_system.model.Reader;
import org.springframework.stereotype.Component;

@Component
public class ReaderMapper {

    /**
     * Преобразует сущность Reader в ReaderDto.
     */
    public ReaderDto toDto(Reader reader) {
        ReaderDto dto = new ReaderDto();
        dto.setId(reader.getId());
        dto.setFirstName(reader.getFirstName());
        dto.setLastName(reader.getLastName());
        dto.setEmail(reader.getEmail());
        dto.setPhoneNumber(reader.getPhoneNumber());
        dto.setRegistrationDate(reader.getRegistrationDate());
        return dto;
    }

    /**
     * Преобразует CreateOrUpdateReaderDto в новую сущность Reader.
     */
    public Reader toEntity(CreateOrUpdateReaderDto dto) {
        Reader reader = new Reader();
        reader.setFirstName(dto.getFirstName());
        reader.setLastName(dto.getLastName());
        reader.setEmail(dto.getEmail());
        reader.setPhoneNumber(dto.getPhoneNumber());
        // registrationDate будет установлен автоматически благодаря @CreationTimestamp
        return reader;
    }

    /**
     * Обновляет существующую сущность Reader данными из DTO.
     */
    public void updateEntityFromDto(Reader reader, CreateOrUpdateReaderDto dto) {
        reader.setFirstName(dto.getFirstName());
        reader.setLastName(dto.getLastName());
        reader.setEmail(dto.getEmail());
        reader.setPhoneNumber(dto.getPhoneNumber());
    }
}