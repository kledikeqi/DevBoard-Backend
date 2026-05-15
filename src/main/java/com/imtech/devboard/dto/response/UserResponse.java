package com.imtech.devboard.dto.response;

import com.imtech.devboard.entity.User;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.UUID;

@Schema(description = "User information response")
public record UserResponse(
        @Schema(description = "User ID", example = "a1b2c3d4-e5f6-7890-abcd-ef1234567890") UUID id,

        @Schema(description = "User email", example = "user@example.com") String email,

        @Schema(description = "First name", example = "John") String firstName,

        @Schema(description = "Last name", example = "Doe") String lastName,

        @Schema(description = "Avatar URL", example = "https://example.com/avatar.jpg") String avatarUrl) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getAvatarUrl());
    }
}