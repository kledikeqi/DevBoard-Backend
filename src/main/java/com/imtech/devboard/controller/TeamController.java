package com.imtech.devboard.controller;

import com.imtech.devboard.dto.response.TeamResponse;
import com.imtech.devboard.entity.User;
import com.imtech.devboard.security.annotation.CurrentUser;
import com.imtech.devboard.service.TeamService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teams")
@RequiredArgsConstructor
@Tag(name = "Teams", description = "Team workspace endpoints")
public class TeamController {
    private final TeamService teamService;

    @GetMapping
    @Operation(summary = "List teams for current user")
    public ResponseEntity<List<TeamResponse>> getTeams(@CurrentUser User user) {
        return ResponseEntity.ok(teamService.getTeamsForUser(user.getId()).stream()
                .map(TeamResponse::from)
                .toList());
    }
}
