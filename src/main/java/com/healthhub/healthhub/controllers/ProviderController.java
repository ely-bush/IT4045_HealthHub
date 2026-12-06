package com.healthhub.healthhub.controllers;

import com.healthhub.healthhub.dtos.ProviderDto;
import com.healthhub.healthhub.services.ProviderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for retrieving and managing healthcare providers.
 */
@RestController
@RequestMapping("/providers")
@RequiredArgsConstructor
public class ProviderController {
    private final ProviderService providerService;

    /**
     * Retrieves all providers, optionally filtered by user.
     *
     * @param userId optional UUID of the user whose providers to retrieve
     * @return the matching providers
     */
    @GetMapping
    public List<ProviderDto> getAllProviders(
            @RequestParam(name = "userId", required = false) UUID userId) {
        return providerService.getAllProviders(userId);
    }

    /**
     * Retrieves a provider by its UUID.
     *
     * @param id the provider UUID
     * @return {@code 200 OK} with the provider, or {@code 404 Not Found} if it does not exist
     */
    @GetMapping("/{id}")
    public ResponseEntity<ProviderDto> getProvider(@PathVariable UUID id) {
        return providerService.getProviderById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Creates a provider for an existing user.
     *
     * @param providerDto the provider data to create
     * @return {@code 201 Created} with the provider, or {@code 400 Bad Request} if its user does not exist
     */
    @PostMapping
    public ResponseEntity<ProviderDto> createProvider(@Valid @RequestBody ProviderDto providerDto) {
        return providerService.createProvider(providerDto)
                .map(provider -> ResponseEntity.status(HttpStatus.CREATED).body(provider))
                .orElse(ResponseEntity.badRequest().build());
    }

    /**
     * Updates an existing provider.
     *
     * @param id the provider UUID
     * @param providerDto the updated provider data
     * @return {@code 200 OK} with the updated provider, {@code 404 Not Found} if the provider
     * does not exist, or {@code 400 Bad Request} if its user does not exist
     */
    @PutMapping("/{id}")
    public ResponseEntity<ProviderDto> updateProvider(@PathVariable UUID id,
                                                      @Valid @RequestBody ProviderDto providerDto) {
        ProviderService.UpdateResult result = providerService.updateProvider(id, providerDto);
        return switch (result.status()) {
            case UPDATED -> ResponseEntity.ok(result.provider());
            case PROVIDER_NOT_FOUND -> ResponseEntity.notFound().build();
            case USER_NOT_FOUND -> ResponseEntity.badRequest().build();
        };
    }

    /**
     * Deletes a provider by its UUID.
     *
     * @param id the provider UUID
     * @return {@code 204 No Content} if deleted, or {@code 404 Not Found} if it does not exist
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProvider(@PathVariable UUID id) {
        return providerService.deleteProvider(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}