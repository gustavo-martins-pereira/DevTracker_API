package com.gustavomp.devtrackerapi.dtos.responses.user;

import io.swagger.v3.oas.annotations.media.Schema;

public record LoginResponseDto(
        @Schema(example = "<jwt>")
        String token
) {}
