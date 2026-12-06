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

/**
 * REST controller for retrieving and managing health logs.
 */
@RestController
@RequestMapping("/health-logs")
@RequiredArgsConstructor
public class HealthLogController {
    private final HealthLogService healthLogService;

    /**
     * Retrieves all health logs, optionally filtered by user.
     *
     * @param userId optional UUID of the user whose health logs to retrieve
     * @return the matching health logs
     */
    @GetMapping
    public List<HealthLogDto> getAllHealthLogs(
            @RequestParam(name = "userId", required = false) UUID userId) {
        return healthLogService.getAllHealthLogs(userId);
    }

    /**
     * Retrieves a health log by its UUID.
     *
     * @param id the health log UUID
     * @return {@code 200 OK} with the health log, or {@code 404 Not Found} if it does not exist
     */
    @GetMapping("/{id}")
    public ResponseEntity<HealthLogDto> getHealthLog(@PathVariable UUID id) {
        return healthLogService.getHealthLogById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Creates a health log for an existing user.
     *
     * @param healthLogDto the health log data to create
     * @return {@code 201 Created} with the health log, or {@code 400 Bad Request} if its user does not exist
     */
    @PostMapping
    public ResponseEntity<HealthLogDto> createHealthLog(
            @Valid @RequestBody HealthLogDto healthLogDto) {
        return healthLogService.createHealthLog(healthLogDto)
                .map(healthLog -> ResponseEntity.status(HttpStatus.CREATED).body(healthLog))
                .orElse(ResponseEntity.badRequest().build());
    }

    /**
     * Updates an existing health log.
     *
     * @param id the health log UUID
     * @param healthLogDto the updated health log data
     * @return {@code 200 OK} with the updated health log, {@code 404 Not Found} if the health log
     * does not exist, or {@code 400 Bad Request} if its user does not exist
     */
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

    /**
     * Deletes a health log by its UUID.
     *
     * @param id the health log UUID
     * @return {@code 204 No Content} if deleted, or {@code 404 Not Found} if it does not exist
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteHealthLog(@PathVariable UUID id) {
        return healthLogService.deleteHealthLog(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
