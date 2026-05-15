package com.imtech.devboard.controller;

import com.imtech.devboard.dto.response.TeamResponse;
import com.imtech.devboard.entity.Team;
import com.imtech.devboard.repository.TeamRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/teams")
@RequiredArgsConstructor
@Tag(name = "Teams", description = "Team management endpoints")
public class TeamController {
    private final TeamRepository teamRepository;

    @GetMapping
    @Operation(summary = "List all teams")
    public ResponseEntity<List<TeamResponse>> getAllTeams() {
        List<TeamResponse> teams = teamRepository.findAll().stream()
                .map(TeamResponse::from)
                .toList();
        return ResponseEntity.ok(teams);
    }
}