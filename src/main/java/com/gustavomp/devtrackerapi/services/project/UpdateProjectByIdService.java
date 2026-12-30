package com.gustavomp.devtrackerapi.services.project;

import com.gustavomp.devtrackerapi.dtos.requests.project.UpdateProjectByIdRequestDto;
import com.gustavomp.devtrackerapi.dtos.responses.project.UpdateProjectByIdResponseDto;
import com.gustavomp.devtrackerapi.mappers.ProjectMapper;
import com.gustavomp.devtrackerapi.models.Project;
import com.gustavomp.devtrackerapi.repositories.ProjectRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UpdateProjectByIdService {

    private final ProjectRepository projectRepository;
    private final ProjectMapper projectMapper;

    public UpdateProjectByIdResponseDto execute(Long id, UpdateProjectByIdRequestDto updateProjectByIdRequestDto) {
        Optional<Project> oldProject = projectRepository.findById(id);
        if (oldProject.isEmpty()) throw new EntityNotFoundException("Project with id " + id + " not found");

        validateDateRange(updateProjectByIdRequestDto, oldProject.get());

        Project project = projectMapper.toEntity(updateProjectByIdRequestDto, oldProject.get());

        Project updatedProject = projectRepository.save(project);

        return projectMapper.toUpdateProjectByIdResponseDto(updatedProject);
    }

    private void validateDateRange(UpdateProjectByIdRequestDto dto, Project project) {
        // Dates are not being changed
        if (dto.startDate() == null && dto.dueDate() == null) return;

        // A missing date keeps its saved value
        LocalDate startDate = dto.startDate() != null ? dto.startDate() : project.getStartDate();
        LocalDate dueDate = dto.dueDate() != null ? dto.dueDate() : project.getDueDate();

        if (startDate.isAfter(dueDate)) {
            throw new IllegalArgumentException("Invalid date range, 'startDate' must not be after 'dueDate'");
        }
    }

}
