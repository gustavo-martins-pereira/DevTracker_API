package com.gustavomp.devtrackerapi.controllers;

import com.gustavomp.devtrackerapi.dtos.requests.project.CreateProjectRequestDto;
import com.gustavomp.devtrackerapi.dtos.requests.project.UpdateProjectByIdRequestDto;
import com.gustavomp.devtrackerapi.dtos.requests.project.UpdateProjectStatusByIdRequestDto;
import com.gustavomp.devtrackerapi.dtos.responses.project.*;
import com.gustavomp.devtrackerapi.models.enums.ProjectStatus;
import com.gustavomp.devtrackerapi.services.project.*;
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
@RequestMapping(value = "/projects")
@AllArgsConstructor
@SecurityRequirement(name = "bearer-key")
public class ProjectController {

    private final CreateProjectService createProjectService;
    private final GetAllProjectsService getAllProjectsService;
    private final GetProjectByIdService getProjectByIdService;
    private final UpdateProjectByIdService updateProjectByIdService;
    private final UpdateProjectStatusByIdService updateProjectStatusByIdService;

    /* ---------- POST ---------- */
    @Operation(
            summary = "Create a project",
            description = "FIXED_PRICE projects require budget, and HOURLY_RATE projects require hourlyRate. The name must be unique, and startDate must not be after dueDate."
    )
    @ApiResponse(responseCode = "201", description = "Project created")
    @ApiResponse(responseCode = "400", ref = "BadRequest")
    @ApiResponse(responseCode = "404", ref = "NotFound")
    @ApiResponse(responseCode = "409", ref = "Conflict")
    @PostMapping
    public ResponseEntity<CreateProjectResponseDto> createProject(
            @RequestBody @Valid CreateProjectRequestDto createProjectRequestDto,
            UriComponentsBuilder uriComponentsBuilder
    ) {
        CreateProjectResponseDto createProjectResponseDto = createProjectService.execute(createProjectRequestDto);

        URI uri = uriComponentsBuilder.path("/projects/{id}")
                .buildAndExpand(createProjectResponseDto.id())
                .toUri();

        return ResponseEntity.created(uri).body(createProjectResponseDto);
    }

    /* ---------- GET ---------- */
    @Operation(
            summary = "List projects",
            description = "Can be filtered by status with the projectStatus parameter."
    )
    @ApiResponse(responseCode = "200", description = "List of projects")
    @ApiResponse(responseCode = "400", ref = "BadRequest")
    @GetMapping
    public ResponseEntity<List<GetAllProjectsResponseDto>> getAllProjects(@RequestParam(required = false) ProjectStatus projectStatus) {
        if (projectStatus != null) {
            return ResponseEntity.ok(getAllProjectsService.execute(projectStatus));
        }

        return ResponseEntity.ok(getAllProjectsService.execute());
    }

    @Operation(
            summary = "Get a project by ID"
    )
    @ApiResponse(responseCode = "200", description = "Project found")
    @ApiResponse(responseCode = "400", ref = "BadRequest")
    @ApiResponse(responseCode = "404", ref = "NotFound")
    @GetMapping("/{id}")
    public ResponseEntity<GetProjectByIdResponseDto> getProjectById(@PathVariable Long id) {
        return ResponseEntity.ok(getProjectByIdService.execute(id));
    }

    /* ---------- PUT ---------- */
    @Operation(
            summary = "Update a project",
            description = "Only the fields sent are changed. startDate must not be after dueDate; when only one of them is sent, it is checked against the saved value of the other."
    )
    @ApiResponse(responseCode = "200", description = "Project updated")
    @ApiResponse(responseCode = "400", ref = "BadRequest")
    @ApiResponse(responseCode = "404", ref = "NotFound")
    @PutMapping(params = "id")
    public ResponseEntity<UpdateProjectByIdResponseDto> updateProjectById(@RequestParam Long id, @RequestBody @Valid UpdateProjectByIdRequestDto updateProjectByIdRequestDto) {
        UpdateProjectByIdResponseDto updateProjectByIdResponseDto = updateProjectByIdService.execute(id, updateProjectByIdRequestDto);

        return ResponseEntity.ok(updateProjectByIdResponseDto);
    }

    /* ---------- PATCH ---------- */
    @Operation(
            summary = "Update the status of a project"
    )
    @ApiResponse(responseCode = "200", description = "Status updated")
    @ApiResponse(responseCode = "400", ref = "BadRequest")
    @ApiResponse(responseCode = "404", ref = "NotFound")
    @PatchMapping(params = "id")
    public ResponseEntity<UpdateProjectStatusByIdResponseDto> updateProjectStatusById(@RequestParam Long id, @RequestBody @Valid UpdateProjectStatusByIdRequestDto updateProjectStatusByIdRequestDto) {
        UpdateProjectStatusByIdResponseDto updateProjectStatusByIdResponseDto = updateProjectStatusByIdService.execute(id, updateProjectStatusByIdRequestDto);

        return ResponseEntity.ok(updateProjectStatusByIdResponseDto);
    }

}
