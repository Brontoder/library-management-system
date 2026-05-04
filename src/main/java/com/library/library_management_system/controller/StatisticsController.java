package com.library.library_management_system.controller;

import com.library.library_management_system.dto.LibraryStatsDto;
import com.library.library_management_system.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatisticsController {
    private final StatisticsService statisticsService;

    @GetMapping
    public ResponseEntity<LibraryStatsDto> getStats() {
        return ResponseEntity.ok(statisticsService.getStats());
    }
}
