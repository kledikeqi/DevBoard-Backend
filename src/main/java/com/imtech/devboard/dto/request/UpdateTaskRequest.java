package com.imtech.devboard.dto.request;

import jakarta.validation.constraints.Size;

public record UpdateTaskRequest(
        @Size(max = 200) String title,
        @Size(max = 2000) String description,
        com.imtech.devboard.entity.enums.TaskStatus status,
        com.imtech.devboard.entity.enums.Priority priority,
        java.util.UUID assignedToId,
        String dueDate,
        Integer storyPoints) {
}