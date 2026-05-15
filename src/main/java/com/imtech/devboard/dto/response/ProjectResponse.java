package com.imtech.devboard.dto.response;

import com.imtech.devboard.entity.Project;
import java.util.UUID;

public record ProjectResponse(
        UUID id, UUID teamId, UUID ownerId, String name, String key, String description, String createdAt,
        String updatedAt) {
    public static ProjectResponse from(Project p) {
        return new ProjectResponse(p.getId(), p.getTeam().getId(), p.getOwner().getId(),
                p.getName(), p.getKey(), p.getDescription(), p.getCreatedAt().toString(),
                p.getUpdatedAt().toString());
    }
}
