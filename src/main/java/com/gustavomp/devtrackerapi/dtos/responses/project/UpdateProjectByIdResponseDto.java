package com.gustavomp.devtrackerapi.dtos.responses.project;

import com.gustavomp.devtrackerapi.models.enums.ProjectStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;

public record UpdateProjectByIdResponseDto(
        @Schema(example = "1")
        Long id,

        @Schema(example = "Online store")
        String name,

        @Schema(example = "Development of an online store")
        String description,

        @Schema(example = "40")
        Integer workedHours,

        @Schema(example = "2026-01-15")
        LocalDate startDate,

        @Schema(example = "2026-06-30")
        LocalDate dueDate,

        @Schema(example = "IN_PROGRESS")
        ProjectStatus projectStatus,

        @Schema(example = "1")
        Long clientId,

        @Schema(allowableValues = {"FIXED_PRICE", "HOURLY_RATE"}, example = "FIXED_PRICE")
        String projectType,

        @Schema(description = "Used in FIXED_PRICE projects", example = "15000.00")
        BigDecimal budget,

        @Schema(description = "Used in HOURLY_RATE projects", example = "120.00")
        BigDecimal hourlyRate
) {}
