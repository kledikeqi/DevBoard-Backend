package com.imtech.devboard.controller;

import com.imtech.devboard.dto.request.CreateProjectRequest;
import com.imtech.devboard.dto.request.UpdateProjectRequest;
import com.imtech.devboard.dto.response.ProjectResponse;
import com.imtech.devboard.entity.User;
import com.imtech.devboard.security.annotation.CurrentUser;
import com.imtech.devboard.service.ProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
@Tag(name = "Projects", description = "Project management endpoints")
public class ProjectController {
    private final ProjectService projectService;

    @GetMapping
    @Operation(summary = "List projects", description = "Returns all projects for a team or user")
    public ResponseEntity<List<ProjectResponse>> getAll(
            @RequestParam(required = false) UUID teamId, @CurrentUser User user) {
        return ResponseEntity.ok(projectService.getProjects(teamId, user.getId()).stream()
                .map(ProjectResponse::from).toList());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get project by ID")
    public ResponseEntity<ProjectResponse> getById(@PathVariable UUID id, @CurrentUser User user) {
        return ResponseEntity.ok(ProjectResponse.from(projectService.getProject(id, user.getId())));
    }

    @PostMapping
    @Operation(summary = "Create project")
    public ResponseEntity<ProjectResponse> create(
            @RequestParam UUID teamId, @Valid @RequestBody CreateProjectRequest req, @CurrentUser User user) {
        return ResponseEntity.ok(ProjectResponse.from(projectService.createProject(teamId, req, user.getId())));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update project")
    public ResponseEntity<ProjectResponse> update(
            @PathVariable UUID id, @Valid @RequestBody UpdateProjectRequest req, @CurrentUser User user) {
        return ResponseEntity.ok(ProjectResponse.from(projectService.updateProject(id, req, user.getId())));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete project")
    public ResponseEntity<Void> delete(@PathVariable UUID id, @CurrentUser User user) {
        projectService.deleteProject(id, user.getId());
        return ResponseEntity.noContent().build();
    }
}