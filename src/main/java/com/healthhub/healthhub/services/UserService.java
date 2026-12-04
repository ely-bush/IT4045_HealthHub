package com.healthhub.healthhub.services;

import com.healthhub.healthhub.dtos.UserDto;
import com.healthhub.healthhub.entities.User;
import com.healthhub.healthhub.mappers.UserMapper;
import com.healthhub.healthhub.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {
    private static final String DEFAULT_PASSWORD = "ChangeMe!";
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public Optional<UserDto> login(String email, String password) {
        // Avoid null-pointer exceptions when blank credentials are submitted
        if (email == null || email.isBlank() || password == null || password.isEmpty()) {
            return Optional.empty();
        }
        log.info("Login attempt for email: {}", email.trim());
        return userRepository.findByEmail(email.trim())
                .filter(user -> password.equals(user.getPassword()))
                .map(userMapper::toDto);
    }

    public List<UserDto> getAllUsers() {
        return userRepository.findAll().stream().map(userMapper::toDto).toList();
    }

    public Optional<UserDto> getUserById(UUID id) {
        return userRepository.findById(id).map(userMapper::toDto);
    }

    public UserDto createUser(UserDto userDto) {
        User user = userMapper.toEntity(userDto);
        // Ensure a non-null password exists when creating users via basic payloads
        if (user.getPassword() == null || user.getPassword().isBlank()) {
            user.setPassword(DEFAULT_PASSWORD);
        }
        return userMapper.toDto(userRepository.save(user));
    }

    public Optional<UserDto> updateUser(UUID id, UserDto userDto) {
        return userRepository.findById(id).map(user -> {
            userMapper.update(userDto, user);
            return userMapper.toDto(userRepository.save(user));
        });
    }

    public boolean deleteUser(UUID id) {
        if (!userRepository.existsById(id)) {
            return false;
        }
        userRepository.deleteById(id);
        return true;
    }
}
