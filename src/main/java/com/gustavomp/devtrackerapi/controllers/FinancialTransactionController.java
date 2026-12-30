package com.gustavomp.devtrackerapi.controllers;

import com.gustavomp.devtrackerapi.dtos.requests.financialtransaction.CreateFTRequestDto;
import com.gustavomp.devtrackerapi.dtos.responses.financialtransaction.CreateFTResponseDto;
import com.gustavomp.devtrackerapi.dtos.responses.financialtransaction.GetAllFTByProjectIdResponseDto;
import com.gustavomp.devtrackerapi.dtos.responses.financialtransaction.GetFTByIdResponseDto;
import com.gustavomp.devtrackerapi.services.financialtransaction.CreateFTService;
import com.gustavomp.devtrackerapi.services.financialtransaction.DeleteFTByIdService;
import com.gustavomp.devtrackerapi.services.financialtransaction.GetAllFTByProjectIdService;
import com.gustavomp.devtrackerapi.services.financialtransaction.GetFTByIdService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import com.gustavomp.devtrackerapi.models.enums.Currency;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/financial-transactions")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearer-key")
public class FinancialTransactionController {

    private final CreateFTService createFTService;
    private final GetAllFTByProjectIdService getAllFTByProjectIdService;
    private final GetFTByIdService getFTByIdService;
    private final DeleteFTByIdService deleteFTByIdService;

    /* ---------- POST ---------- */
    @Operation(
            summary = "Create a financial transaction",
            description = "The amount is recorded in BRL and linked to an existing project."
    )
    @ApiResponse(responseCode = "201", description = "Transaction created")
    @ApiResponse(responseCode = "400", ref = "BadRequest")
    @ApiResponse(responseCode = "404", ref = "NotFound")
    @PostMapping
    public ResponseEntity<CreateFTResponseDto> createFinancialTransaction(
            @RequestBody @Valid CreateFTRequestDto createFTRequestDto,
            UriComponentsBuilder uriComponentsBuilder
    ) {
        CreateFTResponseDto createFTResponseDto = createFTService.execute(createFTRequestDto);

        URI uri = uriComponentsBuilder.path("/financial-transactions/{id}")
                .buildAndExpand(createFTResponseDto.id())
                .toUri();

        return ResponseEntity.created(uri).body(createFTResponseDto);
    }

    /* ---------- GET ---------- */
    @Operation(
            summary = "List the transactions of a project",
            description = "With currency=USD, amounts are converted at the current exchange rate. Returns an empty list if the project does not exist."
    )
    @ApiResponse(responseCode = "200", description = "List of project transactions")
    @ApiResponse(responseCode = "400", ref = "BadRequest")
    @ApiResponse(responseCode = "502", ref = "BadGateway")
    @GetMapping(params = "projectId")
    public ResponseEntity<List<GetAllFTByProjectIdResponseDto>> getAllFinancialTransactionByProjectId(@RequestParam Long projectId, @RequestParam(defaultValue = "BRL") Currency currency) {
        List<GetAllFTByProjectIdResponseDto> financialTransactions = getAllFTByProjectIdService.execute(projectId, currency);

        return new ResponseEntity<>(financialTransactions, HttpStatus.OK);
    }

    @Operation(
            summary = "Get a transaction by ID",
            description = "With currency=USD, the amount is converted at the current exchange rate."
    )
    @ApiResponse(responseCode = "200", description = "Transaction found")
    @ApiResponse(responseCode = "400", ref = "BadRequest")
    @ApiResponse(responseCode = "404", ref = "NotFound")
    @ApiResponse(responseCode = "502", ref = "BadGateway")
    @GetMapping("/{id}")
    public ResponseEntity<GetFTByIdResponseDto> getFinancialTransactionById(@PathVariable Long id, @RequestParam(defaultValue = "BRL") Currency currency) {
        GetFTByIdResponseDto getFTByIdResponseDto = getFTByIdService.execute(id, currency);

        return new ResponseEntity<>(getFTByIdResponseDto, HttpStatus.OK);
    }

    /* ---------- DELETE ---------- */
    @Operation(
            summary = "Delete a transaction",
            description = "The deletion is permanent."
    )
    @ApiResponse(responseCode = "204", description = "Transaction deleted")
    @ApiResponse(responseCode = "400", ref = "BadRequest")
    @ApiResponse(responseCode = "404", ref = "NotFound")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFinancialTransactionById(@PathVariable Long id) {
        deleteFTByIdService.execute(id);

        return ResponseEntity.noContent().build();
    }

}

