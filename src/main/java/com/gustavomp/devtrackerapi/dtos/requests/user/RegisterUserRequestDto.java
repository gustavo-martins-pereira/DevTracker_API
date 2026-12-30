package com.gustavomp.devtrackerapi.dtos.requests.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record RegisterUserRequestDto(
        @NotBlank
        @Schema(example = "john.smith")
        String username,

        @NotBlank
        @Schema(example = "example-password")
        String password
) {}
