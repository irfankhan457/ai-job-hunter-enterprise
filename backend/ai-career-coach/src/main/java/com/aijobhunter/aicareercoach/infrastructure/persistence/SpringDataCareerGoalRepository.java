package com.aijobhunter.aicareercoach.infrastructure.persistence;

import com.aijobhunter.aicareercoach.domain.model.CareerGoal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataCareerGoalRepository extends JpaRepository<CareerGoal, UUID> {

    Optional<CareerGoal> findByIdAndTenantIdAndWorkspaceIdAndDeletedAtIsNull(
            UUID id, UUID tenantId, UUID workspaceId);

    List<CareerGoal> findByTenantIdAndWorkspaceIdAndDeletedAtIsNullOrderByCreatedAtDesc(
            UUID tenantId, UUID workspaceId);
}
