package com.healthhub.healthhub.controllers;

import com.healthhub.healthhub.ApiExceptionHandler;
import com.healthhub.healthhub.dtos.UserDto;
import com.healthhub.healthhub.services.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    private MockMvc mockMvc;
    private UUID id;
    private UserDto dto;

    private static final String VALID_BODY = """
            {"name": "Ely", "email": "ely@example.com"}
            """;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(userController)
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
        id = UUID.randomUUID();
        dto = UserDto.builder().id(id).name("Ely").email("ely@example.com").build();
    }

    // ---- GET /users ----

    @Test
    void getAllUsers_returns200WithList() throws Exception {
        when(userService.getAllUsers()).thenReturn(List.of(dto));

        mockMvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Ely"))
                .andExpect(jsonPath("$[0].email").value("ely@example.com"));
    }

    // ---- GET /users/{id} ----

    @Test
    void getUser_returns200WhenFound() throws Exception {
        when(userService.getUserById(id)).thenReturn(Optional.of(dto));

        mockMvc.perform(get("/users/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.name").value("Ely"));
    }

    @Test
    void getUser_returns404WhenMissing() throws Exception {
        when(userService.getUserById(id)).thenReturn(Optional.empty());

        mockMvc.perform(get("/users/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void getUser_returns400ForMalformedId() throws Exception {
        mockMvc.perform(get("/users/{id}", "not-a-uuid"))
                .andExpect(status().isBadRequest());
    }

    // ---- POST /users ----

    @Test
    void createUser_returns201WithCreatedUser() throws Exception {
        when(userService.createUser(any(UserDto.class))).thenReturn(dto);

        mockMvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.email").value("ely@example.com"));
    }

    @Test
    void createUser_returns400WithFieldMessagesWhenBodyIsEmpty() throws Exception {
        mockMvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.name").value("Name is required"))
                .andExpect(jsonPath("$.email").value("Email is required"));

        verify(userService, never()).createUser(any());
    }

    @Test
    void createUser_returns400ForInvalidEmailFormat() throws Exception {
        mockMvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"Ely\", \"email\": \"not-an-email\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.email").value("Please enter a valid email address"));

        verify(userService, never()).createUser(any());
    }

    @Test
    void createUser_returns409WhenEmailAlreadyExists() throws Exception {
        when(userService.createUser(any(UserDto.class)))
                .thenThrow(new DataIntegrityViolationException("duplicate email"));

        mockMvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").exists());
    }

    // ---- PUT /users/{id} ----

    @Test
    void updateUser_returns200WithUpdatedUser() throws Exception {
        when(userService.updateUser(any(UUID.class), any(UserDto.class))).thenReturn(Optional.of(dto));

        mockMvc.perform(put("/users/{id}", id).contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ely"));
    }

    @Test
    void updateUser_returns404WhenMissing() throws Exception {
        when(userService.updateUser(any(UUID.class), any(UserDto.class))).thenReturn(Optional.empty());

        mockMvc.perform(put("/users/{id}", id).contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateUser_returns400WhenBodyIsInvalid() throws Exception {
        mockMvc.perform(put("/users/{id}", id).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());

        verify(userService, never()).updateUser(any(), any());
    }

    // ---- DELETE /users/{id} ----

    @Test
    void deleteUser_returns204WhenDeleted() throws Exception {
        when(userService.deleteUser(id)).thenReturn(true);

        mockMvc.perform(delete("/users/{id}", id))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteUser_returns404WhenMissing() throws Exception {
        when(userService.deleteUser(id)).thenReturn(false);

        mockMvc.perform(delete("/users/{id}", id))
                .andExpect(status().isNotFound());
    }
}