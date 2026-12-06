package com.healthhub.healthhub.controllers;

import com.healthhub.healthhub.dtos.ChangePasswordRequest;
import com.healthhub.healthhub.dtos.UserDto;
import com.healthhub.healthhub.services.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * REST controller for retrieving and managing user accounts.
 */
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    /**
     * Retrieves all users.
     *
     * @return all users
     */
    @GetMapping
    public List<UserDto> getAllUsers() {
        return userService.getAllUsers();
    }

    /**
     * Retrieves a user by their UUID.
     *
     * @param id the user UUID
     * @return {@code 200 OK} with the user, or {@code 404 Not Found} if the user does not exist
     */
    @GetMapping("/{id}")
    public ResponseEntity<UserDto> getUser(@PathVariable UUID id) {
        return userService.getUserById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Creates a user account.
     *
     * @param userDto the user data to create
     * @return {@code 201 Created} with the created user
     */
    @PostMapping
    public ResponseEntity<UserDto> createUser(@Valid @RequestBody UserDto userDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.createUser(userDto));
    }

    /**
     * Updates an existing user account.
     *
     * @param id the user UUID
     * @param userDto the updated user data
     * @return {@code 200 OK} with the updated user, or {@code 404 Not Found} if the user does not exist
     */
    @PutMapping("/{id}")
    public ResponseEntity<UserDto> updateUser(@PathVariable UUID id,
                                              @Valid @RequestBody UserDto userDto) {
        return userService.updateUser(id, userDto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Deletes a user account and its associated appointments, medications, providers, and health logs.
     *
     * @param id the user UUID
     * @return {@code 204 No Content} if deleted, or {@code 404 Not Found} if the user does not exist
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable UUID id) {
        return userService.deleteUser(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    /**
     * Changes the password for the authenticated user.
     *
     * @param id the UUID of the account whose password is being changed
     * @param request the current and new password values
     * @param session the current HTTP session used to verify authentication and account ownership
     * @return {@code 204 No Content} on success, {@code 401 Unauthorized} if not logged in,
     * {@code 403 Forbidden} if the account belongs to another user, or {@code 400 Bad Request}
     * if the current password is incorrect or the new password is blank
     */
    @PostMapping("/{id}/change-password")
    public ResponseEntity<?> changePassword(
            @PathVariable UUID id,
            @RequestBody ChangePasswordRequest request,
            HttpSession session) {
        UserDto loggedInUser = (UserDto) session.getAttribute(AuthController.SESSION_USER_KEY);
        if (loggedInUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Not logged in"));
        }
        if (!loggedInUser.getId().equals(id)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Cannot change another user's password"));
        }
        boolean updated = userService.changePassword(id, request.getOldPassword(), request.getNewPassword());
        if (!updated) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Current password is incorrect or new password is blank"));
        }
        return ResponseEntity.noContent().build();
    }
}