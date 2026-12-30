package com.gustavomp.devtrackerapi.controllers;

import com.gustavomp.devtrackerapi.dtos.requests.client.CreateClientRequestDto;
import com.gustavomp.devtrackerapi.dtos.requests.client.UpdateClientByIdRequestDto;
import com.gustavomp.devtrackerapi.dtos.responses.client.CreateClientResponseDto;
import com.gustavomp.devtrackerapi.dtos.responses.client.GetAllClientsResponseDto;
import com.gustavomp.devtrackerapi.dtos.responses.client.GetClientByNameResponseDto;
import com.gustavomp.devtrackerapi.dtos.responses.client.UpdateClientByIdResponseDto;
import com.gustavomp.devtrackerapi.services.client.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping(value = "/clients")
@AllArgsConstructor
@SecurityRequirement(name = "bearer-key")
public class ClientController {

    private final CreateClientService createClientService;
    private final GetAllClientsService getAllClientsService;
    private final GetClientByNameService getClientByNameService;
    private final UpdateClientByIdService updateClientByIdService;
    private final DeleteClientByIdService deleteClientByIdService;

    /* ---------- POST ---------- */
    @Operation(
            summary = "Create a client",
            description = "The name, email and phone must be unique."
    )
    @ApiResponse(responseCode = "201", description = "Client created")
    @ApiResponse(responseCode = "400", ref = "BadRequest")
    @ApiResponse(responseCode = "409", ref = "Conflict")
    @PostMapping
    public ResponseEntity<CreateClientResponseDto> createClient(
            @RequestBody @Valid CreateClientRequestDto createClientRequestDto,
            UriComponentsBuilder uriComponentsBuilder
    ) {
        CreateClientResponseDto createClientResponseDto = createClientService.execute(createClientRequestDto);

        URI uri = uriComponentsBuilder.path("/clients")
                .queryParam("name", "{name}")
                .buildAndExpand(createClientResponseDto.name())
                .toUri();

        return ResponseEntity.created(uri).body(createClientResponseDto);
    }

    /* ---------- GET ---------- */
    @Operation(
            summary = "List active clients or get one by name",
            description = "Without the name parameter, returns the list of active clients. With it, returns only the active client with that exact name."
    )
    @ApiResponse(responseCode = "200", description = "List of active clients or, when name is sent, a single client")
    @ApiResponse(responseCode = "404", ref = "NotFound")
    @GetMapping
    public ResponseEntity<List<GetAllClientsResponseDto>> getAllClients() {
        List<GetAllClientsResponseDto> getAllClientsResponseDto = getAllClientsService.execute();

        return ResponseEntity.ok(getAllClientsResponseDto);
    }

    @GetMapping(params = "name")
    public ResponseEntity<GetClientByNameResponseDto> getClientByName(@RequestParam(required = false) String name) {
        GetClientByNameResponseDto getClientByNameResponseDto = getClientByNameService.execute(name);

        return ResponseEntity.ok(getClientByNameResponseDto);
    }

    /* ---------- PUT ---------- */
    @Operation(
            summary = "Update a client",
            description = "Only the fields sent are changed."
    )
    @ApiResponse(responseCode = "200", description = "Client updated")
    @ApiResponse(responseCode = "400", ref = "BadRequest")
    @ApiResponse(responseCode = "404", ref = "NotFound")
    @ApiResponse(responseCode = "409", ref = "Conflict")
    @PutMapping(params = "id")
    public ResponseEntity<UpdateClientByIdResponseDto> updateClientById(@RequestParam Long id, @RequestBody @Valid UpdateClientByIdRequestDto updateClientByIdRequestDto) {
        UpdateClientByIdResponseDto updateClientByIdResponseDto = updateClientByIdService.execute(id,updateClientByIdRequestDto);

        return ResponseEntity.ok(updateClientByIdResponseDto);
    }

    /* ---------- DELETE ---------- */
    @Operation(
            summary = "Deactivate a client",
            description = "The client is not deleted: it just no longer appears in queries."
    )
    @ApiResponse(responseCode = "204", description = "Client deactivated")
    @ApiResponse(responseCode = "400", ref = "BadRequest")
    @ApiResponse(responseCode = "404", ref = "NotFound")
    @DeleteMapping(params = "id")
    public ResponseEntity<Void> deleteClientById(@RequestParam Long id) {
        deleteClientByIdService.execute(id);

        return ResponseEntity.noContent().build();
    }

}
