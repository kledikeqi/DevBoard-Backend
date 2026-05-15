package com.imtech.devboard.repository;

import com.imtech.devboard.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;
import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, UUID> {
    List<Project> findByTeamId(UUID teamId);

    List<Project> findByOwnerId(UUID userId);

    List<Project> findByTeamMembersUserId(UUID userId);

    boolean existsByKeyAndTeamId(String key, UUID teamId);
}
