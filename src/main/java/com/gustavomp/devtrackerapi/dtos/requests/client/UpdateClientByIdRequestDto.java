package com.gustavomp.devtrackerapi.dtos.requests.client;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

public record UpdateClientByIdRequestDto(
        @Size(min = 3, message = "The 'name' must be greater than 2 characters")
        @Schema(example = "John Smith")
        String name,

        @Email(message = "Invalid email format")
        @Schema(example = "john.smith@example.com")
        String email,

        @Pattern(
                regexp = "[0-9]{8}",
                message = "Invalid phone number format (expected: XXXXXXXX)"
        )
        @Schema(example = "12345678")
        String phone
) {}
