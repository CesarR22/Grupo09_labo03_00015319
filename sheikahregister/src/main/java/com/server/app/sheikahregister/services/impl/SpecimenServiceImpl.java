package com.server.app.sheikahregister.services.impl;

import com.server.app.sheikahregister.common.mappers.SpecimenMapper;
import com.server.app.sheikahregister.domain.dto.request.CreateSpecimenRequest;
import com.server.app.sheikahregister.domain.dto.request.UpdateSpecimenRequest;
import com.server.app.sheikahregister.domain.dto.response.PageableResponse;
import com.server.app.sheikahregister.domain.dto.response.SpecimenResponse;
import com.server.app.sheikahregister.domain.entities.Specimen;
import com.server.app.sheikahregister.exceptions.ResourceNotFoundException;
import com.server.app.sheikahregister.repositories.SpecimenRepository;
import com.server.app.sheikahregister.services.SpecimenService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SpecimenServiceImpl implements SpecimenService {

    private final SpecimenRepository specimenRepository;

    private final SpecimenMapper specimenMapper;

    @Override
    @Transactional
    public SpecimenResponse createSpecimen(CreateSpecimenRequest request) {
        Specimen specimen = specimenMapper.toEntity(request);
        Specimen savedSpecimen = specimenRepository.save(specimen);

        return specimenMapper.toDto(savedSpecimen);
    }

    @Override
    public PageableResponse<SpecimenResponse> getAllSpecimens(
            int page,
            int size,
            String sortBy,
            String sortOrder
    ) {
        Sort sort = sortOrder.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<SpecimenResponse> specimenPage = specimenMapper.toDtoPage(
                specimenRepository.findAll(pageable)
        );

        if (specimenPage.getTotalElements() == 0) {
            throw new ResourceNotFoundException("No specimens are registered.");
        }

        return PageableResponse.<SpecimenResponse>builder()
                .content(specimenPage.getContent())
                .page(specimenPage.getNumber())
                .size(specimenPage.getSize())
                .totalElements(specimenPage.getTotalElements())
                .totalPages(specimenPage.getTotalPages())
                .last(specimenPage.isLast())
                .build();
    }

    @Override
    public SpecimenResponse getSpecimenById(UUID id) {
        Specimen specimen = specimenRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Specimen not found."));

        return specimenMapper.toDto(specimen);
    }

    @Override
    @Transactional
    public SpecimenResponse updateSpecimen(UUID id, UpdateSpecimenRequest request) {
        Specimen specimen = specimenRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Specimen not found."));

        specimenMapper.updateEntity(specimen, request);

        Specimen updatedSpecimen = specimenRepository.save(specimen);

        return specimenMapper.toDto(updatedSpecimen);
    }

    @Override
    @Transactional
    public SpecimenResponse deleteSpecimen(UUID id) {
        Specimen specimen = specimenRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Specimen not found."));

        specimenRepository.deleteById(id);

        return specimenMapper.toDto(specimen);
    }
}