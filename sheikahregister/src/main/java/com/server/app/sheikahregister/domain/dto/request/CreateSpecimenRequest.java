package com.server.app.sheikahregister.domain.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateSpecimenRequest {

    @NotBlank(message = "Specimen name cannot be empty.")
    private String name;

    @NotBlank(message = "Region cannot be empty.")
    private String region;

    @NotNull(message = "Danger level is required.")
    @Min(value = 1, message = "Danger level must be at least 1.")
    @Max(value = 10, message = "Danger level cannot be greater than 10.")
    private Integer dangerLevel;

    @NotNull(message = "You must specify if the specimen is friendly.")
    private Boolean isFriendly;
}