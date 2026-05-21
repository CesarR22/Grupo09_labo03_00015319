package com.server.app.sheikahregister.common.mappers;

import com.server.app.sheikahregister.domain.dto.request.CreateSpecimenRequest;
import com.server.app.sheikahregister.domain.dto.request.UpdateSpecimenRequest;
import com.server.app.sheikahregister.domain.dto.response.SpecimenResponse;
import com.server.app.sheikahregister.domain.entities.Specimen;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

@Component
public class SpecimenMapper {

    public Specimen toEntity(CreateSpecimenRequest request) {
        return Specimen.builder()
                .name(request.getName())
                .region(request.getRegion())
                .dangerLevel(request.getDangerLevel())
                .isFriendly(request.getIsFriendly())
                .build();
    }

    public void updateEntity(Specimen specimen, UpdateSpecimenRequest request) {
        specimen.setName(request.getName());
        specimen.setRegion(request.getRegion());
        specimen.setDangerLevel(request.getDangerLevel());
        specimen.setIsFriendly(request.getIsFriendly());
    }

    public SpecimenResponse toDto(Specimen specimen) {
        return SpecimenResponse.builder()
                .id(specimen.getId())
                .name(specimen.getName())
                .region(specimen.getRegion())
                .dangerLevel(specimen.getDangerLevel())
                .isFriendly(specimen.getIsFriendly())
                .build();
    }

    public Page<SpecimenResponse> toDtoPage(Page<Specimen> specimens) {
        return specimens.map(this::toDto);
    }
}