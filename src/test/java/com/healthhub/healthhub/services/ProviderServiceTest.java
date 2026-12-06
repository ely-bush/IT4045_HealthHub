package com.healthhub.healthhub.services;

import com.healthhub.healthhub.dtos.ProviderDto;
import com.healthhub.healthhub.entities.Provider;
import com.healthhub.healthhub.entities.User;
import com.healthhub.healthhub.mappers.ProviderMapper;
import com.healthhub.healthhub.repositories.ProviderRepository;
import com.healthhub.healthhub.repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProviderServiceTest {

    @Mock
    private ProviderRepository providerRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProviderMapper providerMapper;

    @InjectMocks
    private ProviderService providerService;

    private UUID providerId;
    private UUID userId;
    private User user;
    private Provider provider;
    private ProviderDto dto;

    @BeforeEach
    void setUp() {
        providerId = UUID.randomUUID();
        userId = UUID.randomUUID();
        user = User.builder().id(userId).name("Ely").email("ely@example.com").build();
        provider = Provider.builder().id(providerId).name("Dr. Smith").specialty("Cardiology")
                .contactInfo("555-1234").user(user).build();
        dto = ProviderDto.builder().id(providerId).name("Dr. Smith").specialty("Cardiology")
                .contactInfo("555-1234").userId(userId).build();
    }

    // ---- getAllProviders ----

    @Test
    void getAllProviders_withoutUserId_returnsEveryProvider() {
        when(providerRepository.findAll()).thenReturn(List.of(provider));
        when(providerMapper.toDto(provider)).thenReturn(dto);

        assertThat(providerService.getAllProviders(null)).containsExactly(dto);
        verify(providerRepository, never()).findByUser_Id(any());
    }

    @Test
    void getAllProviders_withUserId_filtersByUser() {
        when(providerRepository.findByUser_Id(userId)).thenReturn(List.of(provider));
        when(providerMapper.toDto(provider)).thenReturn(dto);

        assertThat(providerService.getAllProviders(userId)).containsExactly(dto);
        verify(providerRepository, never()).findAll();
    }

    @Test
    void getAllProviders_returnsEmptyListWhenNoneFound() {
        when(providerRepository.findByUser_Id(userId)).thenReturn(List.of());

        assertThat(providerService.getAllProviders(userId)).isEmpty();
    }

    // ---- getProviderById ----

    @Test
    void getProviderById_returnsDtoWhenFound() {
        when(providerRepository.findById(providerId)).thenReturn(Optional.of(provider));
        when(providerMapper.toDto(provider)).thenReturn(dto);

        assertThat(providerService.getProviderById(providerId)).contains(dto);
    }

    @Test
    void getProviderById_returnsEmptyWhenMissing() {
        when(providerRepository.findById(providerId)).thenReturn(Optional.empty());

        assertThat(providerService.getProviderById(providerId)).isEmpty();
    }

    // ---- createProvider ----

    @Test
    void createProvider_attachesUserSavesAndReturnsDto() {
        Provider unsaved = new Provider();
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(providerMapper.toEntity(dto)).thenReturn(unsaved);
        when(providerRepository.save(unsaved)).thenReturn(provider);
        when(providerMapper.toDto(provider)).thenReturn(dto);

        Optional<ProviderDto> result = providerService.createProvider(dto);

        assertThat(result).contains(dto);
        assertThat(unsaved.getUser()).isSameAs(user);
        verify(providerRepository).save(unsaved);
    }

    @Test
    void createProvider_returnsEmptyWhenUserDoesNotExist() {
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThat(providerService.createProvider(dto)).isEmpty();
        verify(providerRepository, never()).save(any());
    }

    @Test
    void createProvider_returnsEmptyWhenUserIdIsNull() {
        dto.setUserId(null);

        assertThat(providerService.createProvider(dto)).isEmpty();
        verify(userRepository, never()).findById(any());
        verify(providerRepository, never()).save(any());
    }

    // ---- updateProvider ----

    @Test
    void updateProvider_updatesExistingProvider() {
        when(providerRepository.findById(providerId)).thenReturn(Optional.of(provider));
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(providerRepository.save(provider)).thenReturn(provider);
        when(providerMapper.toDto(provider)).thenReturn(dto);

        ProviderService.UpdateResult result = providerService.updateProvider(providerId, dto);

        assertThat(result.status()).isEqualTo(ProviderService.UpdateStatus.UPDATED);
        assertThat(result.provider()).isSameAs(dto);
        assertThat(provider.getUser()).isSameAs(user);
        verify(providerMapper).update(dto, provider);
    }

    @Test
    void updateProvider_returnsProviderNotFoundWhenProviderMissing() {
        when(providerRepository.findById(providerId)).thenReturn(Optional.empty());

        ProviderService.UpdateResult result = providerService.updateProvider(providerId, dto);

        assertThat(result.status()).isEqualTo(ProviderService.UpdateStatus.PROVIDER_NOT_FOUND);
        assertThat(result.provider()).isNull();
        verify(providerRepository, never()).save(any());
    }

    @Test
    void updateProvider_returnsUserNotFoundWhenUserMissing() {
        when(providerRepository.findById(providerId)).thenReturn(Optional.of(provider));
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        ProviderService.UpdateResult result = providerService.updateProvider(providerId, dto);

        assertThat(result.status()).isEqualTo(ProviderService.UpdateStatus.USER_NOT_FOUND);
        assertThat(result.provider()).isNull();
        verify(providerRepository, never()).save(any());
    }

    @Test
    void updateProvider_returnsUserNotFoundWhenUserIdIsNull() {
        dto.setUserId(null);
        when(providerRepository.findById(providerId)).thenReturn(Optional.of(provider));

        ProviderService.UpdateResult result = providerService.updateProvider(providerId, dto);

        assertThat(result.status()).isEqualTo(ProviderService.UpdateStatus.USER_NOT_FOUND);
        verify(userRepository, never()).findById(any());
    }

    // ---- deleteProvider ----

    @Test
    void deleteProvider_deletesAndReturnsTrueWhenExists() {
        when(providerRepository.existsById(providerId)).thenReturn(true);

        assertThat(providerService.deleteProvider(providerId)).isTrue();
        verify(providerRepository).deleteById(providerId);
    }

    @Test
    void deleteProvider_returnsFalseWhenMissing() {
        when(providerRepository.existsById(providerId)).thenReturn(false);

        assertThat(providerService.deleteProvider(providerId)).isFalse();
        verify(providerRepository, never()).deleteById(any());
    }
}