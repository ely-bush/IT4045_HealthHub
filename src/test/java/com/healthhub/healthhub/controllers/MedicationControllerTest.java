package com.healthhub.healthhub.controllers;

import com.healthhub.healthhub.ApiExceptionHandler;
import com.healthhub.healthhub.dtos.MedicationDto;
import com.healthhub.healthhub.services.MedicationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class MedicationControllerTest {

    @Mock
    private MedicationService medicationService;

    @InjectMocks
    private MedicationController medicationController;

    private MockMvc mockMvc;
    private UUID id;
    private UUID userId;
    private MedicationDto dto;
    private String body;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(medicationController)
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
        id = UUID.randomUUID();
        userId = UUID.randomUUID();
        dto = MedicationDto.builder().id(id).name("Ibuprofen").dosage("200mg")
                .refillSchedule("Monthly").instructions("Take with food").userId(userId).build();
        body = """
                {"name": "Ibuprofen", "dosage": "200mg", "refillSchedule": "Monthly",
                 "instructions": "Take with food", "userId": "%s"}
                """.formatted(userId);
    }

    // ---- GET /medications ----

    @Test
    void getAllMedications_withoutUserId_passesNullToService() throws Exception {
        when(medicationService.getAllMedications(null)).thenReturn(List.of(dto));

        mockMvc.perform(get("/medications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Ibuprofen"));
    }

    @Test
    void getAllMedications_withUserId_passesItToService() throws Exception {
        when(medicationService.getAllMedications(userId)).thenReturn(List.of(dto));

        mockMvc.perform(get("/medications").param("userId", userId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].userId").value(userId.toString()));

        verify(medicationService).getAllMedications(userId);
    }

    // ---- GET /medications/{id} ----

    @Test
    void getMedication_returns200WhenFound() throws Exception {
        when(medicationService.getMedicationById(id)).thenReturn(Optional.of(dto));

        mockMvc.perform(get("/medications/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.dosage").value("200mg"));
    }

    @Test
    void getMedication_returns404WhenMissing() throws Exception {
        when(medicationService.getMedicationById(id)).thenReturn(Optional.empty());

        mockMvc.perform(get("/medications/{id}", id))
                .andExpect(status().isNotFound());
    }

    // ---- POST /medications ----

    @Test
    void createMedication_returns201WhenCreated() throws Exception {
        when(medicationService.createMedication(any(MedicationDto.class))).thenReturn(Optional.of(dto));

        mockMvc.perform(post("/medications").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.name").value("Ibuprofen"));
    }

    @Test
    void createMedication_returns400WhenUserDoesNotExist() throws Exception {
        when(medicationService.createMedication(any(MedicationDto.class))).thenReturn(Optional.empty());

        mockMvc.perform(post("/medications").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    // ---- PUT /medications/{id} ----

    @Test
    void updateMedication_returns200WhenUpdated() throws Exception {
        when(medicationService.updateMedication(any(UUID.class), any(MedicationDto.class)))
                .thenReturn(new MedicationService.UpdateResult(MedicationService.UpdateStatus.UPDATED, dto));

        mockMvc.perform(put("/medications/{id}", id).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ibuprofen"));
    }

    @Test
    void updateMedication_returns404WhenMedicationNotFound() throws Exception {
        when(medicationService.updateMedication(any(UUID.class), any(MedicationDto.class)))
                .thenReturn(new MedicationService.UpdateResult(MedicationService.UpdateStatus.MEDICATION_NOT_FOUND, null));

        mockMvc.perform(put("/medications/{id}", id).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateMedication_returns400WhenUserNotFound() throws Exception {
        when(medicationService.updateMedication(any(UUID.class), any(MedicationDto.class)))
                .thenReturn(new MedicationService.UpdateResult(MedicationService.UpdateStatus.USER_NOT_FOUND, null));

        mockMvc.perform(put("/medications/{id}", id).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    // ---- DELETE /medications/{id} ----

    @Test
    void deleteMedication_returns204WhenDeleted() throws Exception {
        when(medicationService.deleteMedication(id)).thenReturn(true);

        mockMvc.perform(delete("/medications/{id}", id))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteMedication_returns404WhenMissing() throws Exception {
        when(medicationService.deleteMedication(id)).thenReturn(false);

        mockMvc.perform(delete("/medications/{id}", id))
                .andExpect(status().isNotFound());
    }
}