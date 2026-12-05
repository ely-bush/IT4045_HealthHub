package com.healthhub.healthhub.mappers;

import com.healthhub.healthhub.dtos.ProviderDto;
import com.healthhub.healthhub.entities.Provider;
import com.healthhub.healthhub.entities.User;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class ProviderMapperTest {

    private final ProviderMapper mapper = Mappers.getMapper(ProviderMapper.class);

    @Test
    void toDto_copiesFieldsAndFlattensUserIdFromUser() {
        UUID userId = UUID.randomUUID();
        UUID id = UUID.randomUUID();
        User user = User.builder().id(userId).build();
        Provider provider = Provider.builder().id(id).name("Dr. Smith").specialty("Cardiology")
                .contactInfo("555-1234").user(user).build();

        ProviderDto dto = mapper.toDto(provider);

        assertThat(dto.getId()).isEqualTo(id);
        assertThat(dto.getName()).isEqualTo("Dr. Smith");
        assertThat(dto.getSpecialty()).isEqualTo("Cardiology");
        assertThat(dto.getContactInfo()).isEqualTo("555-1234");
        assertThat(dto.getUserId()).isEqualTo(userId);
    }

    @Test
    void toDto_leavesUserIdNullWhenProviderHasNoUser() {
        Provider provider = Provider.builder().name("Dr. Smith").build();

        assertThat(mapper.toDto(provider).getUserId()).isNull();
    }

    @Test
    void toEntity_ignoresIdAndUser() {
        ProviderDto dto = ProviderDto.builder().id(UUID.randomUUID()).name("Dr. Smith")
                .specialty("Cardiology").contactInfo("555-1234").userId(UUID.randomUUID()).build();

        Provider provider = mapper.toEntity(dto);

        assertThat(provider.getId()).isNull();
        assertThat(provider.getUser()).isNull();
        assertThat(provider.getName()).isEqualTo("Dr. Smith");
        assertThat(provider.getSpecialty()).isEqualTo("Cardiology");
        assertThat(provider.getContactInfo()).isEqualTo("555-1234");
    }

    @Test
    void update_overwritesFieldsButKeepsIdAndUser() {
        UUID id = UUID.randomUUID();
        User user = User.builder().id(UUID.randomUUID()).build();
        Provider provider = Provider.builder().id(id).name("Old").specialty("Old").contactInfo("Old").user(user).build();
        ProviderDto changes = ProviderDto.builder().id(UUID.randomUUID()).name("New").specialty("Neurology")
                .contactInfo("555-9999").userId(UUID.randomUUID()).build();

        mapper.update(changes, provider);

        assertThat(provider.getId()).isEqualTo(id);
        assertThat(provider.getUser()).isSameAs(user);
        assertThat(provider.getName()).isEqualTo("New");
        assertThat(provider.getSpecialty()).isEqualTo("Neurology");
        assertThat(provider.getContactInfo()).isEqualTo("555-9999");
    }
}