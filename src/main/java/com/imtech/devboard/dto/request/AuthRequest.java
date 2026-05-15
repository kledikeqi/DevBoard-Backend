package com.imtech.devboard.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Authentication request for login")
public record AuthRequest(
        @Schema(description = "User email", example = "user@example.com") @NotBlank(message = "Email is required") @Email(message = "Email must be valid") String email,

        @Schema(description = "User password", example = "SecurePass123!") @NotBlank(message = "Password is required") @Size(min = 6, message = "Password must be at least 6 characters") String password) {
}