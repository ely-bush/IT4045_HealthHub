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

/**
 * Service layer for retrieving and managing medications.
 */
@Service
@RequiredArgsConstructor
public class MedicationService {
    private final MedicationRepository medicationRepository;
    private final UserRepository userRepository;
    private final MedicationMapper medicationMapper;

    /**
     * Outcomes supported by a medication update operation.
     */
    public enum UpdateStatus { UPDATED, MEDICATION_NOT_FOUND, USER_NOT_FOUND }

    /**
     * Result of a medication update operation.
     *
     * @param status the outcome of the update
     * @param medication the updated medication, or {@code null} if the update failed
     */
    public record UpdateResult(UpdateStatus status, MedicationDto medication) {
        static UpdateResult of(UpdateStatus status) {
            return new UpdateResult(status, null);
        }
    }

    /**
     * Retrieves all medications, optionally filtered by user.
     *
     * @param userId optional UUID of the user whose medications to retrieve
     * @return the matching medications mapped to DTOs
     */
    @Transactional(readOnly = true)
    public List<MedicationDto> getAllMedications(UUID userId) {
        List<Medication> medications = userId == null
                ? medicationRepository.findAll()
                : medicationRepository.findByUser_Id(userId);
        return medications.stream().map(medicationMapper::toDto).toList();
    }

    /**
     * Finds a medication by its UUID.
     *
     * @param id the medication UUID
     * @return an {@link Optional} containing the medication DTO, or empty if not found
     */
    @Transactional(readOnly = true)
    public Optional<MedicationDto> getMedicationById(UUID id) {
        return medicationRepository.findById(id).map(medicationMapper::toDto);
    }

    /**
     * Creates a medication for an existing user.
     *
     * @param medicationDto the medication data to create
     * @return an {@link Optional} containing the saved medication, or empty if its user ID is missing
     * or does not identify an existing user
     */
    @Transactional
    public Optional<MedicationDto> createMedication(MedicationDto medicationDto) {
        return findUser(medicationDto.getUserId()).map(user -> {
            Medication medication = medicationMapper.toEntity(medicationDto);
            medication.setUser(user);
            return medicationMapper.toDto(medicationRepository.save(medication));
        });
    }

    /**
     * Updates a medication and its user association.
     *
     * @param id the medication UUID
     * @param medicationDto the updated medication data
     * @return an {@link UpdateResult} indicating whether the medication was updated, the medication
     * was not found, or the specified user was not found
     */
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

    /**
     * Deletes a medication if it exists.
     *
     * @param id the medication UUID
     * @return {@code true} if deleted, or {@code false} if no medication has that UUID
     */
    @Transactional
    public boolean deleteMedication(UUID id) {
        if (!medicationRepository.existsById(id)) {
            return false;
        }
        medicationRepository.deleteById(id);
        return true;
    }

    /**
     * Finds a user when a non-null UUID is provided.
     *
     * @param userId the user UUID, or {@code null}
     * @return an {@link Optional} containing the user, or empty if the UUID is null or no user is found
     */
    private Optional<User> findUser(UUID userId) {
        return userId == null ? Optional.empty() : userRepository.findById(userId);
    }
}