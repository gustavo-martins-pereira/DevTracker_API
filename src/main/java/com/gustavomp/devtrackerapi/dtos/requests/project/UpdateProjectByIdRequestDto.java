package com.gustavomp.devtrackerapi.dtos.requests.project;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record UpdateProjectByIdRequestDto(
        @Size(min = 3, message = "The 'name' must be greater than 2 characters")
        @Schema(example = "Online store")
        String name,

        @Size(min = 5, message = "The 'description' must be greater than 4 characters")
        @Schema(example = "Development of an online store")
        String description,

        @PositiveOrZero(message = "The 'workedHours' must be >= than 0")
        @Schema(example = "40")
        Integer workedHours,

        @PastOrPresent
        @Schema(example = "2026-01-15")
        LocalDate startDate,

        @Schema(example = "2026-06-30")
        LocalDate dueDate
) {}
