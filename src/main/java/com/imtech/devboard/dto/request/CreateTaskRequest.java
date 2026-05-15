package com.imtech.devboard.dto.request;

import com.imtech.devboard.entity.enums.Priority;
import com.imtech.devboard.entity.enums.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record CreateTaskRequest(
        @NotBlank String title,
        @Size(max = 2000) String description,
        TaskStatus status,
        Priority priority,
        UUID assignedToId,
        String dueDate) {
}