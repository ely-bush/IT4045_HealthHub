package com.healthhub.healthhub.mappers;

import com.healthhub.healthhub.dtos.UserDto;
import com.healthhub.healthhub.entities.User;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class UserMapperTest {

    private final UserMapper mapper = Mappers.getMapper(UserMapper.class);

    @Test
    void toDto_copiesAllFields() {
        UUID id = UUID.randomUUID();
        User user = User.builder().id(id).name("Ely").email("ely@example.com").build();

        UserDto dto = mapper.toDto(user);

        assertThat(dto.getId()).isEqualTo(id);
        assertThat(dto.getName()).isEqualTo("Ely");
        assertThat(dto.getEmail()).isEqualTo("ely@example.com");
    }

    @Test
    void toDto_returnsNullForNullInput() {
        assertThat(mapper.toDto(null)).isNull();
    }

    @Test
    void toEntity_copiesFieldsButIgnoresId() {
        UserDto dto = UserDto.builder().id(UUID.randomUUID()).name("Ely").email("ely@example.com").build();

        User user = mapper.toEntity(dto);

        assertThat(user.getId()).isNull();
        assertThat(user.getName()).isEqualTo("Ely");
        assertThat(user.getEmail()).isEqualTo("ely@example.com");
    }

    @Test
    void toEntity_startsWithEmptyChildCollections() {
        User user = mapper.toEntity(UserDto.builder().name("Ely").email("ely@example.com").build());

        assertThat(user.getAppointments()).isEmpty();
        assertThat(user.getMedications()).isEmpty();
        assertThat(user.getProviders()).isEmpty();
        assertThat(user.getHealthLogs()).isEmpty();
    }

    @Test
    void update_overwritesNameAndEmailButKeepsId() {
        UUID id = UUID.randomUUID();
        User user = User.builder().id(id).name("Old").email("old@example.com").build();
        UserDto changes = UserDto.builder().id(UUID.randomUUID()).name("New").email("new@example.com").build();

        mapper.update(changes, user);

        assertThat(user.getId()).isEqualTo(id);
        assertThat(user.getName()).isEqualTo("New");
        assertThat(user.getEmail()).isEqualTo("new@example.com");
    }
}