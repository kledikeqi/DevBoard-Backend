package com.imtech.devboard.service;

import com.imtech.devboard.dto.request.CreateTaskRequest;
import com.imtech.devboard.dto.request.MoveTaskRequest;
import com.imtech.devboard.dto.request.UpdateTaskRequest;
import com.imtech.devboard.entity.*;
import com.imtech.devboard.entity.enums.Priority;
import com.imtech.devboard.entity.enums.TaskStatus;
import com.imtech.devboard.exception.ResourceNotFoundException;
import com.imtech.devboard.repository.ProjectRepository;
import com.imtech.devboard.repository.TaskRepository;
import com.imtech.devboard.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TaskService {
    private final TaskRepository taskRepo;
    private final ProjectRepository projectRepo;
    private final UserRepository userRepo;

    public List<Task> getTasks(UUID projectId, String status, UUID assigneeId, UUID userId) {
        TaskStatus parsedStatus = status != null ? TaskStatus.valueOf(status) : null;
        return taskRepo.findVisibleWithFilters(userId, projectId, parsedStatus, assigneeId);
    }

    public Task getTask(UUID id, UUID userId) {
        Task t = taskRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Task"));
        boolean isCreator = t.getCreatedBy().getId().equals(userId);
        boolean isAssignee = t.getAssignedTo() != null && t.getAssignedTo().getId().equals(userId);
        boolean isProjectOwner = t.getProject().getOwner().getId().equals(userId);
        boolean isTeamMember = t.getProject().getTeam().getMembers().stream()
                .anyMatch(member -> member.getUser().getId().equals(userId));
        if (!isCreator && !isAssignee && !isProjectOwner && !isTeamMember) {
            throw new SecurityException("Access denied");
        }
        return t;
    }

    @Transactional
    public Task createTask(UUID projectId, CreateTaskRequest req, UUID userId) {
        Project p = projectRepo.findById(projectId).orElseThrow(() -> new ResourceNotFoundException("Project"));
        User assignee = req.assignedToId() != null ? userRepo.findById(req.assignedToId()).orElse(null) : null;
        Task t = Task.builder()
                .title(req.title()).description(req.description())
                .status(req.status() != null ? req.status() : TaskStatus.BACKLOG)
                .priority(req.priority() != null ? req.priority() : Priority.MEDIUM)
                .project(p).createdBy(userRepo.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User"))).assignedTo(assignee)
                .dueDate(req.dueDate() != null ? LocalDate.parse(req.dueDate()) : null)
                .build();
        return taskRepo.save(t);
    }

    @Transactional
    public Task updateTask(UUID id, UpdateTaskRequest req, UUID userId) {
        Task t = getTask(id, userId);
        if (req.title() != null)
            t.setTitle(req.title());
        if (req.description() != null)
            t.setDescription(req.description());
        if (req.status() != null)
            t.setStatus(req.status());
        if (req.priority() != null)
            t.setPriority(req.priority());
        if (req.assignedToId() != null)
            t.setAssignedTo(userRepo.findById(req.assignedToId()).orElseThrow(() -> new ResourceNotFoundException("User")));
        if (req.storyPoints() != null)
            t.setStoryPoints(req.storyPoints());
        if (req.dueDate() != null)
            t.setDueDate(LocalDate.parse(req.dueDate()));
        return taskRepo.save(t);
    }

    @Transactional
    public Task moveTask(UUID id, MoveTaskRequest req, UUID userId) {
        Task t = getTask(id, userId);
        t.setStatus(req.newStatus());
        return taskRepo.save(t);
    }

    @Transactional
    public Task assignTask(UUID id, UUID assigneeId, UUID userId) {
        Task t = getTask(id, userId);
        User assignee = userRepo.findById(assigneeId).orElseThrow(() -> new ResourceNotFoundException("User"));
        t.setAssignedTo(assignee);
        return taskRepo.save(t);
    }

    @Transactional
    public void deleteTask(UUID id, UUID userId) {
        Task t = getTask(id, userId);
        taskRepo.delete(t);
    }
}
