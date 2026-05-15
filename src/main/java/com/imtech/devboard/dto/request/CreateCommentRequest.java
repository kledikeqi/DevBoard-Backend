package com.imtech.devboard.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCommentRequest(
        @NotBlank(message = "Comment content is required")
        @Size(max = 4000, message = "Comment must be 4000 characters or less")
        String content) {
}
