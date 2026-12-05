package com.healthhub.healthhub.services;

import com.healthhub.healthhub.dtos.UserDto;
import com.healthhub.healthhub.entities.User;
import com.healthhub.healthhub.mappers.UserMapper;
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
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserService userService;

    private UUID id;
    private User user;
    private UserDto dto;

    @BeforeEach
    void setUp() {
        id = UUID.randomUUID();
        user = User.builder().id(id).name("Ely").email("ely@example.com").build();
        dto = UserDto.builder().id(id).name("Ely").email("ely@example.com").build();
    }

    @Test
    void getAllUsers_returnsMappedDtos() {
        when(userRepository.findAll()).thenReturn(List.of(user));
        when(userMapper.toDto(user)).thenReturn(dto);

        List<UserDto> result = userService.getAllUsers();

        assertThat(result).containsExactly(dto);
    }

    @Test
    void getAllUsers_returnsEmptyListWhenNoUsers() {
        when(userRepository.findAll()).thenReturn(List.of());

        assertThat(userService.getAllUsers()).isEmpty();
    }

    @Test
    void getUserById_returnsDtoWhenFound() {
        when(userRepository.findById(id)).thenReturn(Optional.of(user));
        when(userMapper.toDto(user)).thenReturn(dto);

        assertThat(userService.getUserById(id)).contains(dto);
    }

    @Test
    void getUserById_returnsEmptyWhenMissing() {
        when(userRepository.findById(id)).thenReturn(Optional.empty());

        assertThat(userService.getUserById(id)).isEmpty();
    }

    @Test
    void createUser_savesMappedEntityAndReturnsDto() {
        when(userMapper.toEntity(dto)).thenReturn(user);
        when(userRepository.save(user)).thenReturn(user);
        when(userMapper.toDto(user)).thenReturn(dto);

        UserDto result = userService.createUser(dto);

        assertThat(result).isSameAs(dto);
        verify(userRepository).save(user);
    }

    @Test
    void updateUser_updatesExistingUserAndReturnsDto() {
        UserDto changes = UserDto.builder().name("New Name").email("new@example.com").build();
        when(userRepository.findById(id)).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);
        when(userMapper.toDto(user)).thenReturn(dto);

        Optional<UserDto> result = userService.updateUser(id, changes);

        assertThat(result).contains(dto);
        verify(userMapper).update(changes, user);
        verify(userRepository).save(user);
    }

    @Test
    void updateUser_returnsEmptyAndDoesNotSaveWhenMissing() {
        when(userRepository.findById(id)).thenReturn(Optional.empty());

        Optional<UserDto> result = userService.updateUser(id, dto);

        assertThat(result).isEmpty();
        verify(userRepository, never()).save(any());
    }

    @Test
    void deleteUser_deletesAndReturnsTrueWhenUserExists() {
        when(userRepository.existsById(id)).thenReturn(true);

        assertThat(userService.deleteUser(id)).isTrue();
        verify(userRepository).deleteById(id);
    }

    @Test
    void deleteUser_returnsFalseAndDoesNotDeleteWhenMissing() {
        when(userRepository.existsById(id)).thenReturn(false);

        assertThat(userService.deleteUser(id)).isFalse();
        verify(userRepository, never()).deleteById(any());
    }
}