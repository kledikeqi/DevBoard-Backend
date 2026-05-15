package com.imtech.devboard.repository;

import com.imtech.devboard.entity.Team;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface TeamRepository extends JpaRepository<Team, UUID> {
    // Standard CRUD methods are available automatically
}