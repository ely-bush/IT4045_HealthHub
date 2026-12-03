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

@Service
@RequiredArgsConstructor
public class HealthLogService {
    private final HealthLogRepository healthLogRepository;
    private final UserRepository userRepository;
    private final HealthLogMapper healthLogMapper;

    public List<HealthLogDto> getAllHealthLogs(UUID userId) {
        List<HealthLog> healthLogs = userId == null
                ? healthLogRepository.findAll()
                : healthLogRepository.findByUser_Id(userId);
        return healthLogs.stream().map(healthLogMapper::toDto).toList();
    }

    public Optional<HealthLogDto> getHealthLogById(UUID id) {
        return healthLogRepository.findById(id).map(healthLogMapper::toDto);
    }

    public Optional<HealthLogDto> createHealthLog(HealthLogDto healthLogDto) {
        Optional<User> user = userRepository.findById(healthLogDto.getUserId());
        if (user.isEmpty()) {
            return Optional.empty();
        }

        HealthLog healthLog = healthLogMapper.toEntity(healthLogDto);
        healthLog.setUser(user.get());
        return Optional.of(healthLogMapper.toDto(healthLogRepository.save(healthLog)));
    }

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

    public boolean deleteHealthLog(UUID id) {
        if (!healthLogRepository.existsById(id)) {
            return false;
        }
        healthLogRepository.deleteById(id);
        return true;
    }

    public enum UpdateStatus {
        UPDATED,
        HEALTH_LOG_NOT_FOUND,
        USER_NOT_FOUND
    }

    public record UpdateResult(UpdateStatus status, HealthLogDto healthLog) {
    }
}
