package com.aiplatform.codereview.service;

import com.aiplatform.codereview.api.dto.CreateProjectRequest;
import com.aiplatform.codereview.api.dto.ProjectResponse;
import com.aiplatform.codereview.common.ForbiddenException;
import com.aiplatform.codereview.common.NotFoundException;
import com.aiplatform.codereview.domain.ProjectEntity;
import com.aiplatform.codereview.repository.ProjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;

    public ProjectService(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    @Transactional
    public ProjectResponse create(CreateProjectRequest request, com.aiplatform.codereview.domain.UserAccount owner) {
        ProjectEntity project = new ProjectEntity();
        project.setName(request.name());
        project.setDescription(request.description());
        project.setOwner(owner);
        projectRepository.save(project);
        return toResponse(project);
    }

    @Transactional(readOnly = true)
    public List<ProjectResponse> listByOwner(com.aiplatform.codereview.domain.UserAccount owner) {
        return projectRepository.findByOwner(owner).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProjectEntity requireOwnedProject(Long projectId, com.aiplatform.codereview.domain.UserAccount owner) {
        ProjectEntity project = projectRepository.findById(projectId)
                .orElseThrow(() -> new NotFoundException("Project not found"));
        if (!project.getOwner().getId().equals(owner.getId())) {
            throw new ForbiddenException("Not allowed to access this project");
        }
        return project;
    }

    private ProjectResponse toResponse(ProjectEntity entity) {
        return new ProjectResponse(entity.getId(), entity.getName(), entity.getDescription(), entity.getCreatedAt());
    }
}
