package com.gustavomp.devtrackerapi.dtos.responses.client;

import io.swagger.v3.oas.annotations.media.Schema;

public record UpdateClientByIdResponseDto(
        @Schema(example = "1")
        Long id,

        @Schema(example = "John Smith")
        String name,

        @Schema(example = "john.smith@example.com")
        String email,

        @Schema(example = "12345678")
        String phone,

        @Schema(example = "true")
        Boolean active
) {}
