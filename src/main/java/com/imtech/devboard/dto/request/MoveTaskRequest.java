package com.imtech.devboard.dto.request;

import com.imtech.devboard.entity.enums.TaskStatus;
import jakarta.validation.constraints.NotNull;

public record MoveTaskRequest(@NotNull TaskStatus newStatus, Integer newPosition) {
}