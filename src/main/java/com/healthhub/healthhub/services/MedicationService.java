package com.healthhub.healthhub.services;

import com.healthhub.healthhub.dtos.MedicationDto;
import com.healthhub.healthhub.entities.Medication;
import com.healthhub.healthhub.entities.User;
import com.healthhub.healthhub.mappers.MedicationMapper;
import com.healthhub.healthhub.repositories.MedicationRepository;
import com.healthhub.healthhub.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MedicationService {
    private final MedicationRepository medicationRepository;
    private final UserRepository userRepository;
    private final MedicationMapper medicationMapper;

    public enum UpdateStatus { UPDATED, MEDICATION_NOT_FOUND, USER_NOT_FOUND }

    public record UpdateResult(UpdateStatus status, MedicationDto medication) {
        static UpdateResult of(UpdateStatus status) {
            return new UpdateResult(status, null);
        }
    }

    // All medications, or only one user's medications when userId is given
    @Transactional(readOnly = true)
    public List<MedicationDto> getAllMedications(UUID userId) {
        List<Medication> medications = userId == null
                ? medicationRepository.findAll()
                : medicationRepository.findByUser_Id(userId);
        return medications.stream().map(medicationMapper::toDto).toList();
    }

    @Transactional(readOnly = true)
    public Optional<MedicationDto> getMedicationById(UUID id) {
        return medicationRepository.findById(id).map(medicationMapper::toDto);
    }

    // Empty result means the userId was missing or doesn't match a user
    @Transactional
    public Optional<MedicationDto> createMedication(MedicationDto medicationDto) {
        return findUser(medicationDto.getUserId()).map(user -> {
            Medication medication = medicationMapper.toEntity(medicationDto);
            medication.setUser(user);
            return medicationMapper.toDto(medicationRepository.save(medication));
        });
    }

    @Transactional
    public UpdateResult updateMedication(UUID id, MedicationDto medicationDto) {
        Optional<Medication> existing = medicationRepository.findById(id);
        if (existing.isEmpty()) {
            return UpdateResult.of(UpdateStatus.MEDICATION_NOT_FOUND);
        }
        Optional<User> user = findUser(medicationDto.getUserId());
        if (user.isEmpty()) {
            return UpdateResult.of(UpdateStatus.USER_NOT_FOUND);
        }
        Medication medication = existing.get();
        medicationMapper.update(medicationDto, medication);
        medication.setUser(user.get());
        return new UpdateResult(UpdateStatus.UPDATED,
                medicationMapper.toDto(medicationRepository.save(medication)));
    }

    @Transactional
    public boolean deleteMedication(UUID id) {
        if (!medicationRepository.existsById(id)) {
            return false;
        }
        medicationRepository.deleteById(id);
        return true;
    }

    private Optional<User> findUser(UUID userId) {
        return userId == null ? Optional.empty() : userRepository.findById(userId);
    }
}