package com.imtech.devboard.controller;

import com.imtech.devboard.dto.request.CreateTaskRequest;
import com.imtech.devboard.dto.request.MoveTaskRequest;
import com.imtech.devboard.dto.request.UpdateTaskRequest;
import com.imtech.devboard.dto.response.TaskResponse;
import com.imtech.devboard.entity.User;
import com.imtech.devboard.security.annotation.CurrentUser;
import com.imtech.devboard.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
@Tag(name = "Tasks", description = "Task management endpoints")
public class TaskController {
    private final TaskService taskService;

    @GetMapping
    @Operation(summary = "List tasks", description = "Filter by project, status, or assignee")
    public ResponseEntity<List<TaskResponse>> getAll(
            @RequestParam(required = false) UUID projectId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) UUID assigneeId,
            @CurrentUser User user) {
        return ResponseEntity.ok(taskService.getTasks(projectId, status, assigneeId, user.getId()).stream()
                .map(TaskResponse::from).toList());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get task by ID")
    public ResponseEntity<TaskResponse> getById(@PathVariable UUID id, @CurrentUser User user) {
        return ResponseEntity.ok(TaskResponse.from(taskService.getTask(id, user.getId())));
    }

    @PostMapping
    @Operation(summary = "Create task")
    public ResponseEntity<TaskResponse> create(
            @RequestParam UUID projectId, @Valid @RequestBody CreateTaskRequest req, @CurrentUser User user) {
        return ResponseEntity.ok(TaskResponse.from(taskService.createTask(projectId, req, user.getId())));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update task")
    public ResponseEntity<TaskResponse> update(
            @PathVariable UUID id, @Valid @RequestBody UpdateTaskRequest req, @CurrentUser User user) {
        return ResponseEntity.ok(TaskResponse.from(taskService.updateTask(id, req, user.getId())));
    }

    @PatchMapping("/{id}/move")
    @Operation(summary = "Move task to new status/column")
    public ResponseEntity<TaskResponse> move(
            @PathVariable UUID id, @Valid @RequestBody MoveTaskRequest req, @CurrentUser User user) {
        return ResponseEntity.ok(TaskResponse.from(taskService.moveTask(id, req, user.getId())));
    }

    @PatchMapping("/{id}/assign")
    @Operation(summary = "Assign task to user")
    public ResponseEntity<TaskResponse> assign(
            @PathVariable UUID id, @RequestParam UUID assigneeId, @CurrentUser User user) {
        return ResponseEntity.ok(TaskResponse.from(taskService.assignTask(id, assigneeId, user.getId())));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete task")
    public ResponseEntity<Void> delete(@PathVariable UUID id, @CurrentUser User user) {
        taskService.deleteTask(id, user.getId());
        return ResponseEntity.noContent().build();
    }
}