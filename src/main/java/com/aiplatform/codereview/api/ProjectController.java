package com.aiplatform.codereview.api;

import com.aiplatform.codereview.api.dto.CreateProjectRequest;
import com.aiplatform.codereview.api.dto.ProjectResponse;
import com.aiplatform.codereview.service.CurrentUserService;
import com.aiplatform.codereview.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService projectService;
    private final CurrentUserService currentUserService;

    public ProjectController(ProjectService projectService, CurrentUserService currentUserService) {
        this.projectService = projectService;
        this.currentUserService = currentUserService;
    }

    @PostMapping
    public ProjectResponse create(@Valid @RequestBody CreateProjectRequest request) {
        var currentUser = currentUserService.requireCurrentUser();
        return projectService.create(request, currentUser);
    }

    @GetMapping
    public List<ProjectResponse> list() {
        return projectService.listByOwner(currentUserService.requireCurrentUser());
    }
}
