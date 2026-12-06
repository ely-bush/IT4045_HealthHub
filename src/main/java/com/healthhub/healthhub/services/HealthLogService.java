package com.healthhub.healthhub.services;

import com.healthhub.healthhub.dtos.HealthLogDto;
import com.healthhub.healthhub.entities.HealthLog;
import com.healthhub.healthhub.entities.User;
import com.healthhub.healthhub.mappers.HealthLogMapper;
import com.healthhub.healthhub.repositories.HealthLogRepository;
import com.healthhub.healthhub.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service layer for retrieving and managing health logs.
 */
@Service
@RequiredArgsConstructor
public class HealthLogService {
    private final HealthLogRepository healthLogRepository;
    private final UserRepository userRepository;
    private final HealthLogMapper healthLogMapper;

    /**
     * Retrieves all health logs, optionally filtered by user.
     *
     * @param userId optional UUID of the user whose health logs to retrieve
     * @return the matching health logs mapped to DTOs
     */
    public List<HealthLogDto> getAllHealthLogs(UUID userId) {
        List<HealthLog> healthLogs = userId == null
                ? healthLogRepository.findAll()
                : healthLogRepository.findByUser_Id(userId);
        return healthLogs.stream().map(healthLogMapper::toDto).toList();
    }

    /**
     * Finds a health log by its UUID.
     *
     * @param id the health log UUID
     * @return an {@link Optional} containing the health log DTO, or empty if not found
     */
    public Optional<HealthLogDto> getHealthLogById(UUID id) {
        return healthLogRepository.findById(id).map(healthLogMapper::toDto);
    }

    /**
     * Creates a health log for an existing user.
     *
     * @param healthLogDto the health log data to create
     * @return an {@link Optional} containing the saved health log, or empty if its user does not exist
     */
    public Optional<HealthLogDto> createHealthLog(HealthLogDto healthLogDto) {
        Optional<User> user = userRepository.findById(healthLogDto.getUserId());
        if (user.isEmpty()) {
            return Optional.empty();
        }

        HealthLog healthLog = healthLogMapper.toEntity(healthLogDto);
        healthLog.setUser(user.get());
        return Optional.of(healthLogMapper.toDto(healthLogRepository.save(healthLog)));
    }

    /**
     * Updates a health log and its user association.
     *
     * @param id the health log UUID
     * @param healthLogDto the updated health log data
     * @return an {@link UpdateResult} indicating whether the health log was updated, the health log
     * was not found, or the specified user was not found
     */
    public UpdateResult updateHealthLog(UUID id, HealthLogDto healthLogDto) {
        Optional<HealthLog> existingHealthLog = healthLogRepository.findById(id);
        if (existingHealthLog.isEmpty()) {
            return new UpdateResult(UpdateStatus.HEALTH_LOG_NOT_FOUND, null);
        }

        Optional<User> user = userRepository.findById(healthLogDto.getUserId());
        if (user.isEmpty()) {
            return new UpdateResult(UpdateStatus.USER_NOT_FOUND, null);
        }

        HealthLog healthLog = existingHealthLog.get();
        healthLogMapper.update(healthLogDto, healthLog);
        healthLog.setUser(user.get());
        return new UpdateResult(
                UpdateStatus.UPDATED,
                healthLogMapper.toDto(healthLogRepository.save(healthLog)));
    }

    /**
     * Deletes a health log if it exists.
     *
     * @param id the health log UUID
     * @return {@code true} if deleted, or {@code false} if no health log has that UUID
     */
    public boolean deleteHealthLog(UUID id) {
        if (!healthLogRepository.existsById(id)) {
            return false;
        }
        healthLogRepository.deleteById(id);
        return true;
    }

    /**
     * Outcomes supported by a health log update operation.
     */
    public enum UpdateStatus {
        UPDATED,
        HEALTH_LOG_NOT_FOUND,
        USER_NOT_FOUND
    }

    /**
     * Result of a health log update operation.
     *
     * @param status the outcome of the update
     * @param healthLog the updated health log, or {@code null} if the update failed
     */
    public record UpdateResult(UpdateStatus status, HealthLogDto healthLog) {
    }
}
