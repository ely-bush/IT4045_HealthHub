package com.healthhub.healthhub.controllers;

import com.healthhub.healthhub.dtos.AppointmentDto;
import com.healthhub.healthhub.services.AppointmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for retrieving and managing appointments.
 */
@RestController
@RequestMapping("/appointments")
@RequiredArgsConstructor
public class AppointmentController {
    private final AppointmentService appointmentService;

    /**
     * Retrieves all appointments, optionally filtered by user.
     *
     * @param userId optional UUID of the user whose appointments to retrieve
     * @return the matching appointments
     */
    @GetMapping
    public List<AppointmentDto> getAllAppointments(
            @RequestParam(name = "userId", required = false) UUID userId) {
        return appointmentService.getAllAppointments(userId);
    }

    /**
     * Retrieves an appointment by its UUID.
     *
     * @param id the appointment UUID
     * @return {@code 200 OK} with the appointment, or {@code 404 Not Found} if it does not exist
     */
    @GetMapping("/{id}")
    public ResponseEntity<AppointmentDto> getAppointment(@PathVariable UUID id) {
        return appointmentService.getAppointmentById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Creates an appointment for an existing user.
     *
     * @param appointmentDto the appointment data to create
     * @return {@code 201 Created} with the appointment, or {@code 400 Bad Request} if its user does not exist
     */
    @PostMapping
    public ResponseEntity<AppointmentDto> createAppointment(
            @Valid @RequestBody AppointmentDto appointmentDto) {
        return appointmentService.createAppointment(appointmentDto)
                .map(appointment -> ResponseEntity.status(HttpStatus.CREATED).body(appointment))
                .orElse(ResponseEntity.badRequest().build());
    }

    /**
     * Updates an existing appointment.
     *
     * @param id the appointment UUID
     * @param appointmentDto the updated appointment data
     * @return {@code 200 OK} with the updated appointment, {@code 404 Not Found} if the appointment
     * does not exist, or {@code 400 Bad Request} if its user does not exist
     */
    @PutMapping("/{id}")
    public ResponseEntity<AppointmentDto> updateAppointment(
            @PathVariable UUID id,
            @Valid @RequestBody AppointmentDto appointmentDto) {
        AppointmentService.UpdateResult result =
                appointmentService.updateAppointment(id, appointmentDto);
        return switch (result.status()) {
            case UPDATED -> ResponseEntity.ok(result.appointment());
            case APPOINTMENT_NOT_FOUND -> ResponseEntity.notFound().build();
            case USER_NOT_FOUND -> ResponseEntity.badRequest().build();
        };
    }

    /**
     * Deletes an appointment by its UUID.
     *
     * @param id the appointment UUID
     * @return {@code 204 No Content} if deleted, or {@code 404 Not Found} if it does not exist
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAppointment(@PathVariable UUID id) {
        return appointmentService.deleteAppointment(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
