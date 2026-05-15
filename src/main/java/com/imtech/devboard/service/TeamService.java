package com.imtech.devboard.service;

import com.imtech.devboard.entity.Team;
import com.imtech.devboard.repository.TeamMemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TeamService {
    private final TeamMemberRepository teamMemberRepository;

    public List<Team> getTeamsForUser(UUID userId) {
        return teamMemberRepository.findByUserId(userId).stream()
                .map(member -> member.getTeam())
                .toList();
    }
}
