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

@RestController
@RequestMapping("/appointments")
@RequiredArgsConstructor
public class AppointmentController {
    private final AppointmentService appointmentService;

    @GetMapping
    public List<AppointmentDto> getAllAppointments(
            @RequestParam(name = "userId", required = false) UUID userId) {
        return appointmentService.getAllAppointments(userId);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AppointmentDto> getAppointment(@PathVariable UUID id) {
        return appointmentService.getAppointmentById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<AppointmentDto> createAppointment(
            @Valid @RequestBody AppointmentDto appointmentDto) {
        return appointmentService.createAppointment(appointmentDto)
                .map(appointment -> ResponseEntity.status(HttpStatus.CREATED).body(appointment))
                .orElse(ResponseEntity.badRequest().build());
    }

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

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAppointment(@PathVariable UUID id) {
        return appointmentService.deleteAppointment(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
