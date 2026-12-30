package com.gustavomp.devtrackerapi.dtos.responses.project;

import com.gustavomp.devtrackerapi.models.enums.ProjectStatus;
import io.swagger.v3.oas.annotations.media.Schema;

public record UpdateProjectStatusByIdResponseDto(
        @Schema(example = "1")
        Long id,

        @Schema(example = "Online store")
        String name,

        @Schema(example = "IN_PROGRESS")
        ProjectStatus projectStatus,

        @Schema(example = "1")
        Long clientId
) {}
