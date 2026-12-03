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

@Service
@RequiredArgsConstructor
@Slf4j
public class ProviderService {
    private final ProviderRepository providerRepository;
    private final UserRepository userRepository;
    private final ProviderMapper providerMapper;

    public enum UpdateStatus { UPDATED, PROVIDER_NOT_FOUND, USER_NOT_FOUND }

    public record UpdateResult(UpdateStatus status, ProviderDto provider) {
        static UpdateResult of(UpdateStatus status) {
            return new UpdateResult(status, null);
        }
    }

    // All providers, or only one user's providers when userId is given
    @Transactional(readOnly = true)
    public List<ProviderDto> getAllProviders(UUID userId) {
        List<Provider> providers = userId == null
                ? providerRepository.findAll()
                : providerRepository.findByUser_Id(userId);
        return providers.stream().map(providerMapper::toDto).toList();
    }

    @Transactional(readOnly = true)
    public Optional<ProviderDto> getProviderById(UUID id) {
        return providerRepository.findById(id).map(providerMapper::toDto);
    }

    // Empty result means the userId was missing or doesn't match a user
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

    @Transactional
    public boolean deleteProvider(UUID id) {
        if (!providerRepository.existsById(id)) {
            return false;
        }
        providerRepository.deleteById(id);
        return true;
    }

    private Optional<User> findUser(UUID userId) {
        return userId == null ? Optional.empty() : userRepository.findById(userId);
    }
}