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

/**
 * Service layer managing user authentication and user account operations.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {
    private static final String DEFAULT_PASSWORD = "ChangeMe!";
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    /**
     * Authenticates a user by verifying non-blank credentials against stored user records.
     *
     * @param email the user's email address
     * @param password the raw password submitted for login
     * @return an {@link Optional} containing {@link UserDto} when credentials match, or empty otherwise
     */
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

    /**
     * Retrieves all users mapped to safe data transfer objects.
     *
     * @return list of all {@link UserDto} records
     */
    public List<UserDto> getAllUsers() {
        return userRepository.findAll().stream().map(userMapper::toDto).toList();
    }

    /**
     * Finds a user by unique identifier.
     *
     * @param id the user's UUID
     * @return an {@link Optional} containing the matching {@link UserDto}, or empty if not found
     */
    public Optional<UserDto> getUserById(UUID id) {
        return userRepository.findById(id).map(userMapper::toDto);
    }

    /**
     * Creates a new user record and assigns a default password when none is provided.
     *
     * @param userDto incoming user data
     * @return the persisted {@link UserDto}
     */
    public UserDto createUser(UserDto userDto) {
        User user = userMapper.toEntity(userDto);
        // Ensure a non-null password exists when creating users via basic payloads
        if (user.getPassword() == null || user.getPassword().isBlank()) {
            user.setPassword(DEFAULT_PASSWORD);
        }
        return userMapper.toDto(userRepository.save(user));
    }

    /**
     * Updates an existing user's editable fields.
     *
     * @param id the user's UUID
     * @param userDto updated user values
     * @return an {@link Optional} with the updated {@link UserDto}, or empty if the user does not exist
     */
    public Optional<UserDto> updateUser(UUID id, UserDto userDto) {
        return userRepository.findById(id).map(user -> {
            userMapper.update(userDto, user);
            return userMapper.toDto(userRepository.save(user));
        });
    }

    /**
     * Deletes a user by ID if the record exists.
     *
     * @param id the user's UUID
     * @return {@code true} if the user was deleted, or {@code false} if not found
     */
    public boolean deleteUser(UUID id) {
        if (!userRepository.existsById(id)) {
            return false;
        }
        userRepository.deleteById(id);
        return true;
    }
}
