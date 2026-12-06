package com.healthhub.healthhub.controllers;

import com.healthhub.healthhub.ApiExceptionHandler;
import com.healthhub.healthhub.dtos.ProviderDto;
import com.healthhub.healthhub.services.ProviderService;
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
class ProviderControllerTest {

    @Mock
    private ProviderService providerService;

    @InjectMocks
    private ProviderController providerController;

    private MockMvc mockMvc;
    private UUID id;
    private UUID userId;
    private ProviderDto dto;
    private String body;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(providerController)
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
        id = UUID.randomUUID();
        userId = UUID.randomUUID();
        dto = ProviderDto.builder().id(id).name("Dr. Smith").specialty("Cardiology")
                .contactInfo("555-1234").userId(userId).build();
        body = """
                {"name": "Dr. Smith", "specialty": "Cardiology", "contactInfo": "555-1234", "userId": "%s"}
                """.formatted(userId);
    }

    // ---- GET /providers ----

    @Test
    void getAllProviders_withoutUserId_passesNullToService() throws Exception {
        when(providerService.getAllProviders(null)).thenReturn(List.of(dto));

        mockMvc.perform(get("/providers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Dr. Smith"));
    }

    @Test
    void getAllProviders_withUserId_passesItToService() throws Exception {
        when(providerService.getAllProviders(userId)).thenReturn(List.of(dto));

        mockMvc.perform(get("/providers").param("userId", userId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].userId").value(userId.toString()));

        verify(providerService).getAllProviders(userId);
    }

    // ---- GET /providers/{id} ----

    @Test
    void getProvider_returns200WhenFound() throws Exception {
        when(providerService.getProviderById(id)).thenReturn(Optional.of(dto));

        mockMvc.perform(get("/providers/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.specialty").value("Cardiology"));
    }

    @Test
    void getProvider_returns404WhenMissing() throws Exception {
        when(providerService.getProviderById(id)).thenReturn(Optional.empty());

        mockMvc.perform(get("/providers/{id}", id))
                .andExpect(status().isNotFound());
    }

    // ---- POST /providers ----

    @Test
    void createProvider_returns201WhenCreated() throws Exception {
        when(providerService.createProvider(any(ProviderDto.class))).thenReturn(Optional.of(dto));

        mockMvc.perform(post("/providers").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.name").value("Dr. Smith"));
    }

    @Test
    void createProvider_returns400WhenUserDoesNotExist() throws Exception {
        when(providerService.createProvider(any(ProviderDto.class))).thenReturn(Optional.empty());

        mockMvc.perform(post("/providers").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    // ---- PUT /providers/{id} ----

    @Test
    void updateProvider_returns200WhenUpdated() throws Exception {
        when(providerService.updateProvider(any(UUID.class), any(ProviderDto.class)))
                .thenReturn(new ProviderService.UpdateResult(ProviderService.UpdateStatus.UPDATED, dto));

        mockMvc.perform(put("/providers/{id}", id).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Dr. Smith"));
    }

    @Test
    void updateProvider_returns404WhenProviderNotFound() throws Exception {
        when(providerService.updateProvider(any(UUID.class), any(ProviderDto.class)))
                .thenReturn(new ProviderService.UpdateResult(ProviderService.UpdateStatus.PROVIDER_NOT_FOUND, null));

        mockMvc.perform(put("/providers/{id}", id).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateProvider_returns400WhenUserNotFound() throws Exception {
        when(providerService.updateProvider(any(UUID.class), any(ProviderDto.class)))
                .thenReturn(new ProviderService.UpdateResult(ProviderService.UpdateStatus.USER_NOT_FOUND, null));

        mockMvc.perform(put("/providers/{id}", id).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    // ---- DELETE /providers/{id} ----

    @Test
    void deleteProvider_returns204WhenDeleted() throws Exception {
        when(providerService.deleteProvider(id)).thenReturn(true);

        mockMvc.perform(delete("/providers/{id}", id))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteProvider_returns404WhenMissing() throws Exception {
        when(providerService.deleteProvider(id)).thenReturn(false);

        mockMvc.perform(delete("/providers/{id}", id))
                .andExpect(status().isNotFound());
    }
}