package com.imtech.devboard.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateProjectRequest(
        @NotBlank(message = "Name is required") @Size(max = 100) String name,
        @NotBlank(message = "Key is required") @Size(max = 10, message = "Key must be 10 characters or less") String key,
        @Size(max = 500) String description) {
}