package com.server.app.sheikahregister.controllers;

import com.server.app.sheikahregister.domain.dto.request.CreateSpecimenRequest;
import com.server.app.sheikahregister.domain.dto.request.UpdateSpecimenRequest;
import com.server.app.sheikahregister.domain.dto.response.GeneralResponse;
import com.server.app.sheikahregister.services.SpecimenService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/api/specimens")
@RequiredArgsConstructor
public class SpecimenController {

    private final SpecimenService specimenService;

    @PostMapping("/create")
    public ResponseEntity<GeneralResponse> createSpecimen(
            @Valid @RequestBody CreateSpecimenRequest request,
            HttpServletRequest servletRequest
    ) {
        return buildResponse(
                "Specimen created successfully.",
                HttpStatus.CREATED,
                specimenService.createSpecimen(request),
                servletRequest
        );
    }

    @GetMapping("/getAll")
    public ResponseEntity<GeneralResponse> getAllSpecimens(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortOrder,
            HttpServletRequest servletRequest
    ) {
        return buildResponse(
                "Specimens found.",
                HttpStatus.OK,
                specimenService.getAllSpecimens(page, size, sortBy, sortOrder),
                servletRequest
        );
    }

    @GetMapping("/find/{id}")
    public ResponseEntity<GeneralResponse> getSpecimenById(
            @PathVariable UUID id,
            HttpServletRequest servletRequest
    ) {
        return buildResponse(
                "Specimen found.",
                HttpStatus.OK,
                specimenService.getSpecimenById(id),
                servletRequest
        );
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<GeneralResponse> updateSpecimen(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateSpecimenRequest request,
            HttpServletRequest servletRequest
    ) {
        return buildResponse(
                "Specimen updated successfully.",
                HttpStatus.OK,
                specimenService.updateSpecimen(id, request),
                servletRequest
        );
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<GeneralResponse> deleteSpecimen(
            @PathVariable UUID id,
            HttpServletRequest servletRequest
    ) {
        return buildResponse(
                "Specimen deleted successfully.",
                HttpStatus.OK,
                specimenService.deleteSpecimen(id),
                servletRequest
        );
    }

    private ResponseEntity<GeneralResponse> buildResponse(
            String message,
            HttpStatus status,
            Object data,
            HttpServletRequest request
    ) {
        GeneralResponse response = GeneralResponse.builder()
                .message(message)
                .status(status.value())
                .timestamp(LocalDateTime.now())
                .path(request.getRequestURI())
                .data(data)
                .build();

        return ResponseEntity
                .status(status)
                .body(response);
    }
}