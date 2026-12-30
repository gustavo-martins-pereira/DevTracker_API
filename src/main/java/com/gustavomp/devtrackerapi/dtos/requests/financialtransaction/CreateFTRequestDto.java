package com.gustavomp.devtrackerapi.dtos.requests.financialtransaction;

import com.gustavomp.devtrackerapi.models.enums.TransactionType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateFTRequestDto(
        @NotBlank(message = "The 'description' couldn't be blank")
        @Schema(example = "First project installment")
        String description,

        @NotNull(message = "The 'amount' is required")
        @Positive(message = "The 'amount' must be greater than 0")
        @Digits(integer = 10, fraction = 2, message = "The 'amount' format must be invalid (e.g. 1000.00)")
        @Schema(example = "1500.00")
        BigDecimal amount,

        @NotNull(message = "The 'date' is required")
        @Schema(example = "2026-02-10")
        LocalDate date,

        @NotNull(message = "The 'transactionType' is required")
        @Schema(example = "INCOME")
        TransactionType transactionType,

        @NotNull(message = "The 'projectId' is required")
        @Positive(message = "The 'projectId' must be a positive ID")
        @Schema(example = "1")
        Long projectId
) {}
