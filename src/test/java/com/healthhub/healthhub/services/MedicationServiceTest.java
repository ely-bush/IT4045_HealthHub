package com.healthhub.healthhub.services;

import com.healthhub.healthhub.dtos.MedicationDto;
import com.healthhub.healthhub.entities.Medication;
import com.healthhub.healthhub.entities.User;
import com.healthhub.healthhub.mappers.MedicationMapper;
import com.healthhub.healthhub.repositories.MedicationRepository;
import com.healthhub.healthhub.repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MedicationServiceTest {

    @Mock
    private MedicationRepository medicationRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private MedicationMapper medicationMapper;

    @InjectMocks
    private MedicationService medicationService;

    private UUID medicationId;
    private UUID userId;
    private User user;
    private Medication medication;
    private MedicationDto dto;

    @BeforeEach
    void setUp() {
        medicationId = UUID.randomUUID();
        userId = UUID.randomUUID();
        user = User.builder().id(userId).name("Ely").email("ely@example.com").build();
        medication = Medication.builder().id(medicationId).name("Ibuprofen").dosage("200mg")
                .refillSchedule("Monthly").instructions("Take with food").user(user).build();
        dto = MedicationDto.builder().id(medicationId).name("Ibuprofen").dosage("200mg")
                .refillSchedule("Monthly").instructions("Take with food").userId(userId).build();
    }

    // ---- getAllMedications ----

    @Test
    void getAllMedications_withoutUserId_returnsEveryMedication() {
        when(medicationRepository.findAll()).thenReturn(List.of(medication));
        when(medicationMapper.toDto(medication)).thenReturn(dto);

        assertThat(medicationService.getAllMedications(null)).containsExactly(dto);
        verify(medicationRepository, never()).findByUser_Id(any());
    }

    @Test
    void getAllMedications_withUserId_filtersByUser() {
        when(medicationRepository.findByUser_Id(userId)).thenReturn(List.of(medication));
        when(medicationMapper.toDto(medication)).thenReturn(dto);

        assertThat(medicationService.getAllMedications(userId)).containsExactly(dto);
        verify(medicationRepository, never()).findAll();
    }

    @Test
    void getAllMedications_returnsEmptyListWhenNoneFound() {
        when(medicationRepository.findByUser_Id(userId)).thenReturn(List.of());

        assertThat(medicationService.getAllMedications(userId)).isEmpty();
    }

    // ---- getMedicationById ----

    @Test
    void getMedicationById_returnsDtoWhenFound() {
        when(medicationRepository.findById(medicationId)).thenReturn(Optional.of(medication));
        when(medicationMapper.toDto(medication)).thenReturn(dto);

        assertThat(medicationService.getMedicationById(medicationId)).contains(dto);
    }

    @Test
    void getMedicationById_returnsEmptyWhenMissing() {
        when(medicationRepository.findById(medicationId)).thenReturn(Optional.empty());

        assertThat(medicationService.getMedicationById(medicationId)).isEmpty();
    }

    // ---- createMedication ----

    @Test
    void createMedication_attachesUserSavesAndReturnsDto() {
        Medication unsaved = new Medication();
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(medicationMapper.toEntity(dto)).thenReturn(unsaved);
        when(medicationRepository.save(unsaved)).thenReturn(medication);
        when(medicationMapper.toDto(medication)).thenReturn(dto);

        Optional<MedicationDto> result = medicationService.createMedication(dto);

        assertThat(result).contains(dto);
        assertThat(unsaved.getUser()).isSameAs(user);
        verify(medicationRepository).save(unsaved);
    }

    @Test
    void createMedication_returnsEmptyWhenUserDoesNotExist() {
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThat(medicationService.createMedication(dto)).isEmpty();
        verify(medicationRepository, never()).save(any());
    }

    @Test
    void createMedication_returnsEmptyWhenUserIdIsNull() {
        dto.setUserId(null);

        assertThat(medicationService.createMedication(dto)).isEmpty();
        verify(userRepository, never()).findById(any());
        verify(medicationRepository, never()).save(any());
    }

    // ---- updateMedication ----

    @Test
    void updateMedication_updatesExistingMedication() {
        when(medicationRepository.findById(medicationId)).thenReturn(Optional.of(medication));
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(medicationRepository.save(medication)).thenReturn(medication);
        when(medicationMapper.toDto(medication)).thenReturn(dto);

        MedicationService.UpdateResult result = medicationService.updateMedication(medicationId, dto);

        assertThat(result.status()).isEqualTo(MedicationService.UpdateStatus.UPDATED);
        assertThat(result.medication()).isSameAs(dto);
        assertThat(medication.getUser()).isSameAs(user);
        verify(medicationMapper).update(dto, medication);
    }

    @Test
    void updateMedication_returnsMedicationNotFoundWhenMedicationMissing() {
        when(medicationRepository.findById(medicationId)).thenReturn(Optional.empty());

        MedicationService.UpdateResult result = medicationService.updateMedication(medicationId, dto);

        assertThat(result.status()).isEqualTo(MedicationService.UpdateStatus.MEDICATION_NOT_FOUND);
        assertThat(result.medication()).isNull();
        verify(medicationRepository, never()).save(any());
    }

    @Test
    void updateMedication_returnsUserNotFoundWhenUserMissing() {
        when(medicationRepository.findById(medicationId)).thenReturn(Optional.of(medication));
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        MedicationService.UpdateResult result = medicationService.updateMedication(medicationId, dto);

        assertThat(result.status()).isEqualTo(MedicationService.UpdateStatus.USER_NOT_FOUND);
        assertThat(result.medication()).isNull();
        verify(medicationRepository, never()).save(any());
    }

    @Test
    void updateMedication_returnsUserNotFoundWhenUserIdIsNull() {
        dto.setUserId(null);
        when(medicationRepository.findById(medicationId)).thenReturn(Optional.of(medication));

        MedicationService.UpdateResult result = medicationService.updateMedication(medicationId, dto);

        assertThat(result.status()).isEqualTo(MedicationService.UpdateStatus.USER_NOT_FOUND);
        verify(userRepository, never()).findById(any());
    }

    // ---- deleteMedication ----

    @Test
    void deleteMedication_deletesAndReturnsTrueWhenExists() {
        when(medicationRepository.existsById(medicationId)).thenReturn(true);

        assertThat(medicationService.deleteMedication(medicationId)).isTrue();
        verify(medicationRepository).deleteById(medicationId);
    }

    @Test
    void deleteMedication_returnsFalseWhenMissing() {
        when(medicationRepository.existsById(medicationId)).thenReturn(false);

        assertThat(medicationService.deleteMedication(medicationId)).isFalse();
        verify(medicationRepository, never()).deleteById(any());
    }
}