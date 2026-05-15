package com.imtech.devboard.dto.response;

import com.imtech.devboard.entity.Team;

import java.util.UUID;

public record TeamResponse(UUID id, String name, String description, String createdAt, String updatedAt) {
    public static TeamResponse from(Team team) {
        return new TeamResponse(
                team.getId(),
                team.getName(),
                team.getDescription(),
                team.getCreatedAt().toString(),
                team.getUpdatedAt().toString());
    }
}
