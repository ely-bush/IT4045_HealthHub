package com.healthhub.healthhub.services;

import com.healthhub.healthhub.dtos.AppointmentDto;
import com.healthhub.healthhub.entities.Appointment;
import com.healthhub.healthhub.entities.User;
import com.healthhub.healthhub.mappers.AppointmentMapper;
import com.healthhub.healthhub.repositories.AppointmentRepository;
import com.healthhub.healthhub.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service layer for retrieving and managing appointments.
 */
@Service
@RequiredArgsConstructor
public class AppointmentService {
    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;
    private final AppointmentMapper appointmentMapper;

    /**
     * Retrieves all appointments, optionally filtered by user.
     *
     * @param userId optional UUID of the user whose appointments to retrieve
     * @return the matching appointments mapped to DTOs
     */
    public List<AppointmentDto> getAllAppointments(UUID userId) {
        List<Appointment> appointments = userId == null
                ? appointmentRepository.findAll()
                : appointmentRepository.findByUser_Id(userId);
        return appointments.stream().map(appointmentMapper::toDto).toList();
    }

    /**
     * Finds an appointment by its UUID.
     *
     * @param id the appointment UUID
     * @return an {@link Optional} containing the appointment DTO, or empty if not found
     */
    public Optional<AppointmentDto> getAppointmentById(UUID id) {
        return appointmentRepository.findById(id).map(appointmentMapper::toDto);
    }

    /**
     * Creates an appointment for an existing user.
     *
     * @param appointmentDto the appointment data to create
     * @return an {@link Optional} containing the saved appointment, or empty if its user does not exist
     */
    public Optional<AppointmentDto> createAppointment(AppointmentDto appointmentDto) {
        Optional<User> user = userRepository.findById(appointmentDto.getUserId());
        if (user.isEmpty()) {
            return Optional.empty();
        }

        Appointment appointment = appointmentMapper.toEntity(appointmentDto);
        appointment.setUser(user.get());
        return Optional.of(appointmentMapper.toDto(appointmentRepository.save(appointment)));
    }

    /**
     * Updates an appointment and its user association.
     *
     * @param id the appointment UUID
     * @param appointmentDto the updated appointment data
     * @return an {@link UpdateResult} indicating whether the appointment was updated, the appointment
     * was not found, or the specified user was not found
     */
    public UpdateResult updateAppointment(UUID id, AppointmentDto appointmentDto) {
        Optional<Appointment> existingAppointment = appointmentRepository.findById(id);
        if (existingAppointment.isEmpty()) {
            return new UpdateResult(UpdateStatus.APPOINTMENT_NOT_FOUND, null);
        }

        Optional<User> user = userRepository.findById(appointmentDto.getUserId());
        if (user.isEmpty()) {
            return new UpdateResult(UpdateStatus.USER_NOT_FOUND, null);
        }

        Appointment appointment = existingAppointment.get();
        appointmentMapper.update(appointmentDto, appointment);
        appointment.setUser(user.get());
        return new UpdateResult(
                UpdateStatus.UPDATED,
                appointmentMapper.toDto(appointmentRepository.save(appointment)));
    }

    /**
     * Deletes an appointment if it exists.
     *
     * @param id the appointment UUID
     * @return {@code true} if deleted, or {@code false} if no appointment has that UUID
     */
    public boolean deleteAppointment(UUID id) {
        if (!appointmentRepository.existsById(id)) {
            return false;
        }
        appointmentRepository.deleteById(id);
        return true;
    }

    /**
     * Outcomes supported by an appointment update operation.
     */
    public enum UpdateStatus {
        UPDATED,
        APPOINTMENT_NOT_FOUND,
        USER_NOT_FOUND
    }

    /**
     * Result of an appointment update operation.
     *
     * @param status the outcome of the update
     * @param appointment the updated appointment, or {@code null} if the update failed
     */
    public record UpdateResult(UpdateStatus status, AppointmentDto appointment) {
    }
}
