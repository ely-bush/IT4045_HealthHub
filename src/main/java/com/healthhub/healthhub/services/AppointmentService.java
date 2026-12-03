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

@Service
@RequiredArgsConstructor
public class AppointmentService {
    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;
    private final AppointmentMapper appointmentMapper;

    public List<AppointmentDto> getAllAppointments(UUID userId) {
        List<Appointment> appointments = userId == null
                ? appointmentRepository.findAll()
                : appointmentRepository.findByUser_Id(userId);
        return appointments.stream().map(appointmentMapper::toDto).toList();
    }

    public Optional<AppointmentDto> getAppointmentById(UUID id) {
        return appointmentRepository.findById(id).map(appointmentMapper::toDto);
    }

    public Optional<AppointmentDto> createAppointment(AppointmentDto appointmentDto) {
        Optional<User> user = userRepository.findById(appointmentDto.getUserId());
        if (user.isEmpty()) {
            return Optional.empty();
        }

        Appointment appointment = appointmentMapper.toEntity(appointmentDto);
        appointment.setUser(user.get());
        return Optional.of(appointmentMapper.toDto(appointmentRepository.save(appointment)));
    }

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

    public boolean deleteAppointment(UUID id) {
        if (!appointmentRepository.existsById(id)) {
            return false;
        }
        appointmentRepository.deleteById(id);
        return true;
    }

    public enum UpdateStatus {
        UPDATED,
        APPOINTMENT_NOT_FOUND,
        USER_NOT_FOUND
    }

    public record UpdateResult(UpdateStatus status, AppointmentDto appointment) {
    }
}
