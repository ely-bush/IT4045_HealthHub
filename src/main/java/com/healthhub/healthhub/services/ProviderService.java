package com.healthhub.healthhub.services;

import com.healthhub.healthhub.dtos.ProviderDto;
import com.healthhub.healthhub.entities.Provider;
import com.healthhub.healthhub.entities.User;
import com.healthhub.healthhub.mappers.ProviderMapper;
import com.healthhub.healthhub.repositories.ProviderRepository;
import com.healthhub.healthhub.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProviderService {
    private final ProviderRepository providerRepository;
    private final UserRepository userRepository;
    private final ProviderMapper providerMapper;

    public List<ProviderDto> getAllProviders(UUID userId) {
        List<Provider> providers = userId == null
                ? providerRepository.findAll()
                : providerRepository.findByUser_Id(userId);
        return providers.stream().map(providerMapper::toDto).toList();
    }

    public Optional<ProviderDto> getProviderById(UUID id) {
        return providerRepository.findById(id).map(providerMapper::toDto);
    }

    public Optional<ProviderDto> createProvider(ProviderDto providerDto) {
        Optional<User> user = userRepository.findById(providerDto.getUserId());
        if (user.isEmpty()) {
            return Optional.empty();
        }

        Provider provider = providerMapper.toEntity(providerDto);
        provider.setUser(user.get());
        return Optional.of(providerMapper.toDto(providerRepository.save(provider)));
    }

    public UpdateResult updateProvider(UUID id, ProviderDto providerDto) {
        Optional<Provider> existingProvider = providerRepository.findById(id);
        if (existingProvider.isEmpty()) {
            return new UpdateResult(UpdateStatus.PROVIDER_NOT_FOUND, null);
        }

        Optional<User> user = userRepository.findById(providerDto.getUserId());
        if (user.isEmpty()) {
            return new UpdateResult(UpdateStatus.USER_NOT_FOUND, null);
        }

        Provider provider = existingProvider.get();
        providerMapper.update(providerDto, provider);
        provider.setUser(user.get());
        return new UpdateResult(
                UpdateStatus.UPDATED,
                providerMapper.toDto(providerRepository.save(provider)));
    }

    public boolean deleteProvider(UUID id) {
        if (!providerRepository.existsById(id)) {
            return false;
        }
        providerRepository.deleteById(id);
        return true;
    }

    public enum UpdateStatus {
        UPDATED,
        PROVIDER_NOT_FOUND,
        USER_NOT_FOUND
    }

    public record UpdateResult(UpdateStatus status, ProviderDto provider) {
    }
}
