package com.healthhub.healthhub.mappers;

import com.healthhub.healthhub.dtos.MedicationDto;
import com.healthhub.healthhub.entities.Medication;
import com.healthhub.healthhub.entities.User;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class MedicationMapperTest {

    private final MedicationMapper mapper = Mappers.getMapper(MedicationMapper.class);

    @Test
    void toDto_copiesFieldsAndFlattensUserIdFromUser() {
        UUID userId = UUID.randomUUID();
        UUID id = UUID.randomUUID();
        User user = User.builder().id(userId).build();
        Medication medication = Medication.builder().id(id).name("Ibuprofen").dosage("200mg")
                .refillSchedule("Monthly").instructions("Take with food").user(user).build();

        MedicationDto dto = mapper.toDto(medication);

        assertThat(dto.getId()).isEqualTo(id);
        assertThat(dto.getName()).isEqualTo("Ibuprofen");
        assertThat(dto.getDosage()).isEqualTo("200mg");
        assertThat(dto.getRefillSchedule()).isEqualTo("Monthly");
        assertThat(dto.getInstructions()).isEqualTo("Take with food");
        assertThat(dto.getUserId()).isEqualTo(userId);
    }

    @Test
    void toDto_leavesUserIdNullWhenMedicationHasNoUser() {
        Medication medication = Medication.builder().name("Ibuprofen").build();

        assertThat(mapper.toDto(medication).getUserId()).isNull();
    }

    @Test
    void toEntity_ignoresIdAndUser() {
        MedicationDto dto = MedicationDto.builder().id(UUID.randomUUID()).name("Ibuprofen").dosage("200mg")
                .refillSchedule("Monthly").instructions("Take with food").userId(UUID.randomUUID()).build();

        Medication medication = mapper.toEntity(dto);

        assertThat(medication.getId()).isNull();
        assertThat(medication.getUser()).isNull();
        assertThat(medication.getName()).isEqualTo("Ibuprofen");
        assertThat(medication.getDosage()).isEqualTo("200mg");
        assertThat(medication.getRefillSchedule()).isEqualTo("Monthly");
        assertThat(medication.getInstructions()).isEqualTo("Take with food");
    }

    @Test
    void update_overwritesFieldsButKeepsIdAndUser() {
        UUID id = UUID.randomUUID();
        User user = User.builder().id(UUID.randomUUID()).build();
        Medication medication = Medication.builder().id(id).name("Old").dosage("1mg").user(user).build();
        MedicationDto changes = MedicationDto.builder().id(UUID.randomUUID()).name("New").dosage("5mg")
                .refillSchedule("Weekly").instructions("At night").userId(UUID.randomUUID()).build();

        mapper.update(changes, medication);

        assertThat(medication.getId()).isEqualTo(id);
        assertThat(medication.getUser()).isSameAs(user);
        assertThat(medication.getName()).isEqualTo("New");
        assertThat(medication.getDosage()).isEqualTo("5mg");
        assertThat(medication.getRefillSchedule()).isEqualTo("Weekly");
        assertThat(medication.getInstructions()).isEqualTo("At night");
    }
}