package com.healthhub.healthhub.controllers;

import com.healthhub.healthhub.dtos.MedicationDto;
import com.healthhub.healthhub.services.MedicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for retrieving and managing medications.
 */
@RestController
@RequestMapping("/medications")
@RequiredArgsConstructor
public class MedicationController {
    private final MedicationService medicationService;

    /**
     * Retrieves all medications, optionally filtered by user.
     *
     * @param userId optional UUID of the user whose medications to retrieve
     * @return the matching medications
     */
    @GetMapping
    public List<MedicationDto> getAllMedications(
            @RequestParam(name = "userId", required = false) UUID userId) {
        return medicationService.getAllMedications(userId);
    }

    /**
     * Retrieves a medication by its UUID.
     *
     * @param id the medication UUID
     * @return {@code 200 OK} with the medication, or {@code 404 Not Found} if it does not exist
     */
    @GetMapping("/{id}")
    public ResponseEntity<MedicationDto> getMedication(@PathVariable UUID id) {
        return medicationService.getMedicationById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Creates a medication for an existing user.
     *
     * @param medicationDto the medication data to create
     * @return {@code 201 Created} with the medication, or {@code 400 Bad Request} if its user does not exist
     */
    @PostMapping
    public ResponseEntity<MedicationDto> createMedication(@Valid @RequestBody MedicationDto medicationDto) {
        return medicationService.createMedication(medicationDto)
                .map(medication -> ResponseEntity.status(HttpStatus.CREATED).body(medication))
                .orElse(ResponseEntity.badRequest().build());
    }

    /**
     * Updates an existing medication.
     *
     * @param id the medication UUID
     * @param medicationDto the updated medication data
     * @return {@code 200 OK} with the updated medication, {@code 404 Not Found} if the medication
     * does not exist, or {@code 400 Bad Request} if its user does not exist
     */
    @PutMapping("/{id}")
    public ResponseEntity<MedicationDto> updateMedication(@PathVariable UUID id,
                                                          @Valid @RequestBody MedicationDto medicationDto) {
        MedicationService.UpdateResult result = medicationService.updateMedication(id, medicationDto);
        return switch (result.status()) {
            case UPDATED -> ResponseEntity.ok(result.medication());
            case MEDICATION_NOT_FOUND -> ResponseEntity.notFound().build();
            case USER_NOT_FOUND -> ResponseEntity.badRequest().build();
        };
    }

    /**
     * Deletes a medication by its UUID.
     *
     * @param id the medication UUID
     * @return {@code 204 No Content} if deleted, or {@code 404 Not Found} if it does not exist
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMedication(@PathVariable UUID id) {
        return medicationService.deleteMedication(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}