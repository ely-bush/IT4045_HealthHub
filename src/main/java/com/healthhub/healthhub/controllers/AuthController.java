package com.healthhub.healthhub.controllers;

import com.healthhub.healthhub.dtos.LoginRequestDto;
import com.healthhub.healthhub.dtos.UserDto;
import com.healthhub.healthhub.services.UserService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST controller handling session-based sign-in, sign-out, and active session lookup.
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    public static final String SESSION_USER_KEY = "loggedInUser";

    private final UserService userService;

    /**
     * Validates email and password and stores the authenticated user in the HTTP session.
     *
     * @param request login credentials containing email and password
     * @param session the current HTTP session
     * @return {@code 200 OK} with {@link UserDto} on success, or {@code 401 Unauthorized} on failure
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequestDto request, HttpSession session) {
        return userService.login(request.getEmail(), request.getPassword())
                .<ResponseEntity<?>>map(userDto -> {
                    session.setAttribute(SESSION_USER_KEY, userDto);
                    return ResponseEntity.ok(userDto);
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "Invalid email or password")));
    }

    /**
     * Invalidates the current HTTP session to log the user out.
     *
     * @param session the current HTTP session
     * @return {@code 200 OK} confirmation message
     */
    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpSession session) {
        session.invalidate();
        return ResponseEntity.ok(Map.of("message", "Logged out"));
    }

    /**
     * Returns the currently logged-in user from the HTTP session, if present.
     *
     * @param session the current HTTP session
     * @return {@code 200 OK} with {@link UserDto} if logged in, or {@code 401 Unauthorized} otherwise
     */
    @GetMapping("/me")
    public ResponseEntity<?> currentUser(HttpSession session) {
        UserDto user = (UserDto) session.getAttribute(SESSION_USER_KEY);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Not logged in"));
        }
        return ResponseEntity.ok(user);
    }
}