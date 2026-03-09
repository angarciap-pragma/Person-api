package com.onclass.person.infrastructure.input.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record EnrollPersonRequest(
        @Schema(description = "Person email used as unique enrollment identity", example = "student@onclass.com")
        @NotBlank String email,
        @Schema(description = "Target bootcamp iteration id", example = "10")
        @NotNull @Positive Long bootcampId
) {}
