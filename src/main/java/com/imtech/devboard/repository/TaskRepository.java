package com.imtech.devboard.repository;

import com.imtech.devboard.entity.Task;
import com.imtech.devboard.entity.enums.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.UUID;
import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, UUID> {
    List<Task> findByProjectId(UUID projectId);

    List<Task> findByAssignedToId(UUID userId);

    @Query("""
            select distinct t from Task t
            where t.createdBy.id = :userId
               or t.assignedTo.id = :userId
               or t.project.owner.id = :userId
               or exists (
                    select tm.id from TeamMember tm
                    where tm.team = t.project.team and tm.user.id = :userId
               )
            """)
    List<Task> findVisibleToUser(UUID userId);

    default List<Task> findVisibleWithFilters(UUID userId, UUID projectId, TaskStatus status, UUID assigneeId) {
        return findVisibleToUser(userId).stream()
                .filter(task -> projectId == null || task.getProject().getId().equals(projectId))
                .filter(task -> status == null || task.getStatus() == status)
                .filter(task -> assigneeId == null || task.getAssignedTo() != null && task.getAssignedTo().getId().equals(assigneeId))
                .toList();
    }

    default List<Task> findByProjectIdAndStatusOrAssigneeId(UUID projectId, TaskStatus status, UUID assigneeId) {
        if (projectId != null && status != null) {
            return findByProjectIdAndStatus(projectId, status);
        } else if (assigneeId != null) {
            return findByAssignedToId(assigneeId);
        } else if (projectId != null) {
            return findByProjectId(projectId);
        }
        return findAll();
    }

    List<Task> findByProjectIdAndStatus(UUID projectId, TaskStatus status);
}
