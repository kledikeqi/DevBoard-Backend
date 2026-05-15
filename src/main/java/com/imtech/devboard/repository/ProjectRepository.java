package com.imtech.devboard.repository;

import com.imtech.devboard.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.UUID;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectRepository extends JpaRepository<Project, UUID> {
    List<Project> findByTeamId(UUID teamId);

    List<Project> findByOwnerId(UUID userId);

    boolean existsByKeyAndTeamId(String key, UUID teamId);
}