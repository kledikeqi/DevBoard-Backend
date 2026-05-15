package com.imtech.devboard.service;

import com.imtech.devboard.dto.request.CreateProjectRequest;
import com.imtech.devboard.dto.request.UpdateProjectRequest;
import com.imtech.devboard.exception.DuplicateResourceException;
import com.imtech.devboard.entity.Project;
import com.imtech.devboard.entity.Team;
import com.imtech.devboard.entity.User;
import com.imtech.devboard.exception.ResourceNotFoundException;
import com.imtech.devboard.repository.ProjectRepository;
import com.imtech.devboard.repository.TeamRepository;
import com.imtech.devboard.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProjectService {
    private final ProjectRepository projectRepo;
    private final TeamRepository teamRepo;
    private final UserRepository userRepo;

    public List<Project> getProjects(UUID teamId, UUID userId) {
        return teamId != null ? projectRepo.findByTeamId(teamId) : projectRepo.findByTeamMembersUserId(userId);
    }

    public Project getProject(UUID id, UUID userId) {
        Project p = projectRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Project"));
        boolean isOwner = p.getOwner().getId().equals(userId);
        boolean isTeamMember = p.getTeam().getMembers().stream()
                .anyMatch(member -> member.getUser().getId().equals(userId));
        if (!isOwner && !isTeamMember)
            throw new SecurityException("Access denied");
        return p;
    }

    @Transactional
    public Project createProject(UUID teamId, CreateProjectRequest req, UUID userId) {
        Team team = teamRepo.findById(teamId).orElseThrow(() -> new ResourceNotFoundException("Team"));
        User owner = userRepo.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User"));
        boolean isTeamMember = team.getMembers().stream()
                .anyMatch(member -> member.getUser().getId().equals(userId));
        if (!isTeamMember) {
            throw new SecurityException("Access denied");
        }
        if (projectRepo.existsByKeyAndTeamId(req.key(), teamId)) {
            throw new DuplicateResourceException("Project key already exists for this team: " + req.key());
        }
        Project p = Project.builder()
                .name(req.name()).key(req.key()).description(req.description())
                .team(team)
                .owner(owner)
                .build();
        return projectRepo.save(p);
    }

    @Transactional
    public Project updateProject(UUID id, UpdateProjectRequest req, UUID userId) {
        Project p = getProject(id, userId);
        if (req.name() != null)
            p.setName(req.name());
        if (req.description() != null)
            p.setDescription(req.description());
        return projectRepo.save(p);
    }

    @Transactional
    public void deleteProject(UUID id, UUID userId) {
        Project p = getProject(id, userId);
        projectRepo.delete(p);
    }
}
