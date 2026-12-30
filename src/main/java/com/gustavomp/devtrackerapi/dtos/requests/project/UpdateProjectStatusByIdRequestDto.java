package com.gustavomp.devtrackerapi.dtos.requests.project;

import com.gustavomp.devtrackerapi.models.enums.ProjectStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record UpdateProjectStatusByIdRequestDto(
        @NotNull
        @Schema(example = "IN_PROGRESS")
        ProjectStatus projectStatus
) {}
