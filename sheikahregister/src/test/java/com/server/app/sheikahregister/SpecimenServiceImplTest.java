package com.server.app.sheikahregister;

import com.server.app.sheikahregister.common.mappers.SpecimenMapper;
import com.server.app.sheikahregister.domain.dto.request.CreateSpecimenRequest;
import com.server.app.sheikahregister.domain.dto.request.UpdateSpecimenRequest;
import com.server.app.sheikahregister.domain.dto.response.PageableResponse;
import com.server.app.sheikahregister.domain.dto.response.SpecimenResponse;
import com.server.app.sheikahregister.domain.entities.Specimen;
import com.server.app.sheikahregister.exceptions.ResourceNotFoundException;
import com.server.app.sheikahregister.repositories.SpecimenRepository;
import com.server.app.sheikahregister.services.impl.SpecimenServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SpecimenServiceImplTest {

    @Mock
    private SpecimenRepository specimenRepository;

    @Mock
    private SpecimenMapper specimenMapper;

    @InjectMocks
    private SpecimenServiceImpl specimenService;

    @Test
    void createSpecimenShouldSaveAndReturnResponse() {
        CreateSpecimenRequest request = CreateSpecimenRequest.builder()
                .name("Guardian")
                .region("Hyrule Field")
                .dangerLevel(9)
                .isFriendly(false)
                .build();

        Specimen specimen = Specimen.builder()
                .name("Guardian")
                .region("Hyrule Field")
                .dangerLevel(9)
                .isFriendly(false)
                .build();

        Specimen savedSpecimen = Specimen.builder()
                .id(UUID.randomUUID())
                .name("Guardian")
                .region("Hyrule Field")
                .dangerLevel(9)
                .isFriendly(false)
                .build();

        SpecimenResponse response = SpecimenResponse.builder()
                .id(savedSpecimen.getId())
                .name("Guardian")
                .region("Hyrule Field")
                .dangerLevel(9)
                .isFriendly(false)
                .build();

        when(specimenMapper.toEntity(request)).thenReturn(specimen);
        when(specimenRepository.save(specimen)).thenReturn(savedSpecimen);
        when(specimenMapper.toDto(savedSpecimen)).thenReturn(response);

        SpecimenResponse result = specimenService.createSpecimen(request);

        assertThat(result.getId()).isEqualTo(savedSpecimen.getId());
        assertThat(result.getName()).isEqualTo("Guardian");
        assertThat(result.getRegion()).isEqualTo("Hyrule Field");
        assertThat(result.getDangerLevel()).isEqualTo(9);
        assertThat(result.getIsFriendly()).isFalse();

        verify(specimenMapper).toEntity(request);
        verify(specimenRepository).save(specimen);
        verify(specimenMapper).toDto(savedSpecimen);
    }

    @Test
    void getSpecimenByIdShouldReturnSpecimenWhenExists() {
        UUID id = UUID.randomUUID();

        Specimen specimen = Specimen.builder()
                .id(id)
                .name("Bokoblin")
                .region("Great Plateau")
                .dangerLevel(3)
                .isFriendly(false)
                .build();

        SpecimenResponse response = SpecimenResponse.builder()
                .id(id)
                .name("Bokoblin")
                .region("Great Plateau")
                .dangerLevel(3)
                .isFriendly(false)
                .build();

        when(specimenRepository.findById(id)).thenReturn(Optional.of(specimen));
        when(specimenMapper.toDto(specimen)).thenReturn(response);

        SpecimenResponse result = specimenService.getSpecimenById(id);

        assertThat(result.getId()).isEqualTo(id);
        assertThat(result.getName()).isEqualTo("Bokoblin");

        verify(specimenRepository).findById(id);
        verify(specimenMapper).toDto(specimen);
    }

    @Test
    void getSpecimenByIdShouldThrowExceptionWhenSpecimenDoesNotExist() {
        UUID id = UUID.randomUUID();

        when(specimenRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> specimenService.getSpecimenById(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Specimen not found.");

        verify(specimenRepository).findById(id);
        verify(specimenMapper, never()).toDto(any());
    }

    @Test
    void getAllSpecimensShouldReturnPageableResponse() {
        Specimen specimen = Specimen.builder()
                .id(UUID.randomUUID())
                .name("Lynel")
                .region("Akkala")
                .dangerLevel(10)
                .isFriendly(false)
                .build();

        SpecimenResponse response = SpecimenResponse.builder()
                .id(specimen.getId())
                .name("Lynel")
                .region("Akkala")
                .dangerLevel(10)
                .isFriendly(false)
                .build();

        Pageable pageable = PageRequest.of(0, 10, Sort.by("id").ascending());
        Page<Specimen> specimenPage = new PageImpl<>(List.of(specimen), pageable, 1);
        Page<SpecimenResponse> responsePage = new PageImpl<>(List.of(response), pageable, 1);

        when(specimenRepository.findAll(pageable)).thenReturn(specimenPage);
        when(specimenMapper.toDtoPage(specimenPage)).thenReturn(responsePage);

        PageableResponse<SpecimenResponse> result = specimenService.getAllSpecimens(0, 10, "id", "asc");

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getName()).isEqualTo("Lynel");
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getTotalPages()).isEqualTo(1);

        verify(specimenRepository).findAll(pageable);
        verify(specimenMapper).toDtoPage(specimenPage);
    }

    @Test
    void getAllSpecimensShouldThrowExceptionWhenEmpty() {
        Pageable pageable = PageRequest.of(0, 10, Sort.by("id").ascending());
        Page<Specimen> specimenPage = Page.empty(pageable);
        Page<SpecimenResponse> responsePage = Page.empty(pageable);

        when(specimenRepository.findAll(pageable)).thenReturn(specimenPage);
        when(specimenMapper.toDtoPage(specimenPage)).thenReturn(responsePage);

        assertThatThrownBy(() -> specimenService.getAllSpecimens(0, 10, "id", "asc"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("No specimens are registered.");

        verify(specimenRepository).findAll(pageable);
        verify(specimenMapper).toDtoPage(specimenPage);
    }

    @Test
    void updateSpecimenShouldUpdateAndReturnResponse() {
        UUID id = UUID.randomUUID();

        UpdateSpecimenRequest request = UpdateSpecimenRequest.builder()
                .name("Updated Guardian")
                .region("Central Hyrule")
                .dangerLevel(8)
                .isFriendly(false)
                .build();

        Specimen specimen = Specimen.builder()
                .id(id)
                .name("Guardian")
                .region("Hyrule Field")
                .dangerLevel(9)
                .isFriendly(false)
                .build();

        Specimen updatedSpecimen = Specimen.builder()
                .id(id)
                .name("Updated Guardian")
                .region("Central Hyrule")
                .dangerLevel(8)
                .isFriendly(false)
                .build();

        SpecimenResponse response = SpecimenResponse.builder()
                .id(id)
                .name("Updated Guardian")
                .region("Central Hyrule")
                .dangerLevel(8)
                .isFriendly(false)
                .build();

        when(specimenRepository.findById(id)).thenReturn(Optional.of(specimen));
        doAnswer(invocation -> {
            specimen.setName(request.getName());
            specimen.setRegion(request.getRegion());
            specimen.setDangerLevel(request.getDangerLevel());
            specimen.setIsFriendly(request.getIsFriendly());
            return null;
        }).when(specimenMapper).updateEntity(specimen, request);
        when(specimenRepository.save(specimen)).thenReturn(updatedSpecimen);
        when(specimenMapper.toDto(updatedSpecimen)).thenReturn(response);

        SpecimenResponse result = specimenService.updateSpecimen(id, request);

        assertThat(result.getName()).isEqualTo("Updated Guardian");
        assertThat(result.getRegion()).isEqualTo("Central Hyrule");
        assertThat(result.getDangerLevel()).isEqualTo(8);

        verify(specimenRepository).findById(id);
        verify(specimenMapper).updateEntity(specimen, request);
        verify(specimenRepository).save(specimen);
        verify(specimenMapper).toDto(updatedSpecimen);
    }

    @Test
    void deleteSpecimenShouldDeleteAndReturnDeletedSpecimen() {
        UUID id = UUID.randomUUID();

        Specimen specimen = Specimen.builder()
                .id(id)
                .name("Keese")
                .region("Cave")
                .dangerLevel(1)
                .isFriendly(false)
                .build();

        SpecimenResponse response = SpecimenResponse.builder()
                .id(id)
                .name("Keese")
                .region("Cave")
                .dangerLevel(1)
                .isFriendly(false)
                .build();

        when(specimenRepository.findById(id)).thenReturn(Optional.of(specimen));
        when(specimenMapper.toDto(specimen)).thenReturn(response);

        SpecimenResponse result = specimenService.deleteSpecimen(id);

        assertThat(result.getId()).isEqualTo(id);
        assertThat(result.getName()).isEqualTo("Keese");

        verify(specimenRepository).findById(id);
        verify(specimenRepository).deleteById(id);
        verify(specimenMapper).toDto(specimen);
    }
}