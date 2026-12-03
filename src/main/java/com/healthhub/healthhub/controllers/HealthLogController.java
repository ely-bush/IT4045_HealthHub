package com.healthhub.healthhub.controllers;

import com.healthhub.healthhub.dtos.HealthLogDto;
import com.healthhub.healthhub.services.HealthLogService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/health-logs")
@RequiredArgsConstructor
public class HealthLogController {
    private final HealthLogService healthLogService;

    @GetMapping
    public List<HealthLogDto> getAllHealthLogs(
            @RequestParam(name = "userId", required = false) UUID userId) {
        return healthLogService.getAllHealthLogs(userId);
    }

    @GetMapping("/{id}")
    public ResponseEntity<HealthLogDto> getHealthLog(@PathVariable UUID id) {
        return healthLogService.getHealthLogById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<HealthLogDto> createHealthLog(
            @Valid @RequestBody HealthLogDto healthLogDto) {
        return healthLogService.createHealthLog(healthLogDto)
                .map(healthLog -> ResponseEntity.status(HttpStatus.CREATED).body(healthLog))
                .orElse(ResponseEntity.badRequest().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<HealthLogDto> updateHealthLog(
            @PathVariable UUID id,
            @Valid @RequestBody HealthLogDto healthLogDto) {
        HealthLogService.UpdateResult result =
                healthLogService.updateHealthLog(id, healthLogDto);
        return switch (result.status()) {
            case UPDATED -> ResponseEntity.ok(result.healthLog());
            case HEALTH_LOG_NOT_FOUND -> ResponseEntity.notFound().build();
            case USER_NOT_FOUND -> ResponseEntity.badRequest().build();
        };
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteHealthLog(@PathVariable UUID id) {
        return healthLogService.deleteHealthLog(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
