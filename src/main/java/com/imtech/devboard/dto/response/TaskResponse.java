package com.imtech.devboard.dto.response;

import com.imtech.devboard.entity.Task;
import java.util.UUID;

public record TaskResponse(
        UUID id, UUID projectId, String title, String description,
        String status, String priority, UUID createdById, UUID assignedToId,
        Integer storyPoints, String dueDate, String createdAt, String updatedAt, String projectName) {
    public static TaskResponse from(Task t) {
        return new TaskResponse(t.getId(), t.getProject().getId(), t.getTitle(), t.getDescription(),
                t.getStatus().name(), t.getPriority().name(),
                t.getCreatedBy().getId(),
                t.getAssignedTo() != null ? t.getAssignedTo().getId() : null,
                t.getStoryPoints(), t.getDueDate() != null ? t.getDueDate().toString() : null,
                t.getCreatedAt().toString(), t.getUpdatedAt().toString(), t.getProject().getName());
    }
}
