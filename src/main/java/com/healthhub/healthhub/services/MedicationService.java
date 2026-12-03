package com.healthhub.healthhub.services;

import com.healthhub.healthhub.dtos.MedicationDto;
import com.healthhub.healthhub.entities.Medication;
import com.healthhub.healthhub.entities.User;
import com.healthhub.healthhub.mappers.MedicationMapper;
import com.healthhub.healthhub.repositories.MedicationRepository;
import com.healthhub.healthhub.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MedicationService {
    private final MedicationRepository medicationRepository;
    private final UserRepository userRepository;
    private final MedicationMapper medicationMapper;

    public List<MedicationDto> getAllMedications(UUID userId) {
        List<Medication> medications = userId == null
                ? medicationRepository.findAll()
                : medicationRepository.findByUser_Id(userId);
        return medications.stream().map(medicationMapper::toDto).toList();
    }

    public Optional<MedicationDto> getMedicationById(UUID id) {
        return medicationRepository.findById(id).map(medicationMapper::toDto);
    }

    public Optional<MedicationDto> createMedication(MedicationDto medicationDto) {
        Optional<User> user = userRepository.findById(medicationDto.getUserId());
        if (user.isEmpty()) {
            return Optional.empty();
        }

        Medication medication = medicationMapper.toEntity(medicationDto);
        medication.setUser(user.get());
        return Optional.of(medicationMapper.toDto(medicationRepository.save(medication)));
    }

    public UpdateResult updateMedication(UUID id, MedicationDto medicationDto) {
        Optional<Medication> existingMedication = medicationRepository.findById(id);
        if (existingMedication.isEmpty()) {
            return new UpdateResult(UpdateStatus.MEDICATION_NOT_FOUND, null);
        }

        Optional<User> user = userRepository.findById(medicationDto.getUserId());
        if (user.isEmpty()) {
            return new UpdateResult(UpdateStatus.USER_NOT_FOUND, null);
        }

        Medication medication = existingMedication.get();
        medicationMapper.update(medicationDto, medication);
        medication.setUser(user.get());
        return new UpdateResult(
                UpdateStatus.UPDATED,
                medicationMapper.toDto(medicationRepository.save(medication)));
    }

    public boolean deleteMedication(UUID id) {
        if (!medicationRepository.existsById(id)) {
            return false;
        }
        medicationRepository.deleteById(id);
        return true;
    }

    public enum UpdateStatus {
        UPDATED,
        MEDICATION_NOT_FOUND,
        USER_NOT_FOUND
    }

    public record UpdateResult(UpdateStatus status, MedicationDto medication) {
    }
}
