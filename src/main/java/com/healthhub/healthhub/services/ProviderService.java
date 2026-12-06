package com.healthhub.healthhub.services;

import com.healthhub.healthhub.dtos.ProviderDto;
import com.healthhub.healthhub.entities.Provider;
import com.healthhub.healthhub.entities.User;
import com.healthhub.healthhub.mappers.ProviderMapper;
import com.healthhub.healthhub.repositories.ProviderRepository;
import com.healthhub.healthhub.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service layer for retrieving and managing healthcare providers.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ProviderService {
    private final ProviderRepository providerRepository;
    private final UserRepository userRepository;
    private final ProviderMapper providerMapper;

    /**
     * Outcomes supported by a provider update operation.
     */
    public enum UpdateStatus { UPDATED, PROVIDER_NOT_FOUND, USER_NOT_FOUND }

    /**
     * Result of a provider update operation.
     *
     * @param status the outcome of the update
     * @param provider the updated provider, or {@code null} if the update failed
     */
    public record UpdateResult(UpdateStatus status, ProviderDto provider) {
        static UpdateResult of(UpdateStatus status) {
            return new UpdateResult(status, null);
        }
    }

    /**
     * Retrieves all providers, optionally filtered by user.
     *
     * @param userId optional UUID of the user whose providers to retrieve
     * @return the matching providers mapped to DTOs
     */
    @Transactional(readOnly = true)
    public List<ProviderDto> getAllProviders(UUID userId) {
        List<Provider> providers = userId == null
                ? providerRepository.findAll()
                : providerRepository.findByUser_Id(userId);
        return providers.stream().map(providerMapper::toDto).toList();
    }

    /**
     * Finds a provider by its UUID.
     *
     * @param id the provider UUID
     * @return an {@link Optional} containing the provider DTO, or empty if not found
     */
    @Transactional(readOnly = true)
    public Optional<ProviderDto> getProviderById(UUID id) {
        return providerRepository.findById(id).map(providerMapper::toDto);
    }

    /**
     * Creates a provider for an existing user.
     *
     * @param providerDto the provider data to create
     * @return an {@link Optional} containing the saved provider, or empty if its user ID is missing
     * or does not identify an existing user
     */
    @Transactional
    public Optional<ProviderDto> createProvider(ProviderDto providerDto) {
        log.info("createProvider: received name={} userId={}",
                providerDto.getName(), providerDto.getUserId());

        Optional<User> user = findUser(providerDto.getUserId());
        log.info("createProvider: user found = {}", user.isPresent());

        return user.map(u -> {
            Provider provider = providerMapper.toEntity(providerDto);
            provider.setUser(u);
            return providerMapper.toDto(providerRepository.save(provider));
        });
    }

    /**
     * Updates a provider and its user association.
     *
     * @param id the provider UUID
     * @param providerDto the updated provider data
     * @return an {@link UpdateResult} indicating whether the provider was updated, the provider
     * was not found, or the specified user was not found
     */
    @Transactional
    public UpdateResult updateProvider(UUID id, ProviderDto providerDto) {
        Optional<Provider> existing = providerRepository.findById(id);
        if (existing.isEmpty()) {
            return UpdateResult.of(UpdateStatus.PROVIDER_NOT_FOUND);
        }
        Optional<User> user = findUser(providerDto.getUserId());
        if (user.isEmpty()) {
            return UpdateResult.of(UpdateStatus.USER_NOT_FOUND);
        }
        Provider provider = existing.get();
        providerMapper.update(providerDto, provider);
        provider.setUser(user.get());
        return new UpdateResult(UpdateStatus.UPDATED,
                providerMapper.toDto(providerRepository.save(provider)));
    }

    /**
     * Deletes a provider if it exists.
     *
     * @param id the provider UUID
     * @return {@code true} if deleted, or {@code false} if no provider has that UUID
     */
    @Transactional
    public boolean deleteProvider(UUID id) {
        if (!providerRepository.existsById(id)) {
            return false;
        }
        providerRepository.deleteById(id);
        return true;
    }

    /**
     * Finds a user when a non-null UUID is provided.
     *
     * @param userId the user UUID, or {@code null}
     * @return an {@link Optional} containing the user, or empty if the UUID is null or no user is found
     */
    private Optional<User> findUser(UUID userId) {
        return userId == null ? Optional.empty() : userRepository.findById(userId);
    }
}