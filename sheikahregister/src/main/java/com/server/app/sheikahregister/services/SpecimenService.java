package com.server.app.sheikahregister.services;

import com.server.app.sheikahregister.domain.dto.request.CreateSpecimenRequest;
import com.server.app.sheikahregister.domain.dto.request.UpdateSpecimenRequest;
import com.server.app.sheikahregister.domain.dto.response.PageableResponse;
import com.server.app.sheikahregister.domain.dto.response.SpecimenResponse;

import java.util.UUID;

public interface SpecimenService {

    SpecimenResponse createSpecimen(CreateSpecimenRequest request);

    PageableResponse<SpecimenResponse> getAllSpecimens(
            int page,
            int size,
            String sortBy,
            String sortOrder
    );

    SpecimenResponse getSpecimenById(UUID id);

    SpecimenResponse updateSpecimen(UUID id, UpdateSpecimenRequest request);

    SpecimenResponse deleteSpecimen(UUID id);
}