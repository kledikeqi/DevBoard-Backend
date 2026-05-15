package com.imtech.devboard.service;

import com.imtech.devboard.dto.request.CreateProjectRequest;
import com.imtech.devboard.dto.request.UpdateProjectRequest;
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
        if (teamId != null) {
            return projectRepo.findByTeamId(teamId);
        }
        return projectRepo.findByOwnerId(userId);
    }

    public Project getProject(UUID id, UUID userId) {
        Project p = projectRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", id.toString()));
        if (!p.getOwner().getId().equals(userId)) {
            throw new SecurityException("Access denied");
        }
        return p;
    }

    @Transactional
    public Project createProject(UUID teamId, CreateProjectRequest req, UUID userId) {
        Team team = teamRepo.findById(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("Team", teamId.toString()));

        User owner = userRepo.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId.toString()));

        if (projectRepo.existsByKeyAndTeamId(req.key(), teamId)) {
            throw new IllegalArgumentException("Project key '" + req.key() + "' already exists in this team");
        }

        // create project
        Project project = Project.builder()
                .name(req.name())
                .key(req.key())
                .description(req.description())
                .team(team)
                .owner(owner)
                .build();

        return projectRepo.save(project);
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