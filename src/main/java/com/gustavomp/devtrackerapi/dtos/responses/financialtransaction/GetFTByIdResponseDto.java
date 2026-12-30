package com.gustavomp.devtrackerapi.dtos.responses.financialtransaction;

import com.gustavomp.devtrackerapi.models.enums.TransactionType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;

public record GetFTByIdResponseDto(
        @Schema(example = "1")
        Long id,

        @Schema(example = "First project installment")
        String description,

        @Schema(example = "1500.00")
        BigDecimal amount,

        @Schema(example = "2026-02-10")
        LocalDate date,

        @Schema(example = "INCOME")
        TransactionType transactionType,

        @Schema(example = "1")
        Long projectId,

        @Schema(example = "1")
        Long clientId,

        @Schema(allowableValues = {"FIXED_PRICE", "HOURLY_RATE"}, example = "FIXED_PRICE")
        String projectType
) {}
