package com.aijobhunter.aicareercoach.infrastructure.persistence;

import com.aijobhunter.aicareercoach.domain.model.CareerMilestone;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataCareerMilestoneRepository extends JpaRepository<CareerMilestone, UUID> {

    Optional<CareerMilestone> findByIdAndTenantIdAndDeletedAtIsNull(UUID id, UUID tenantId);

    List<CareerMilestone> findByTenantIdAndRoadmapIdAndDeletedAtIsNullOrderByOrdinalAsc(
            UUID tenantId, UUID roadmapId);

    List<CareerMilestone> findByTenantIdAndWorkspaceIdAndDeletedAtIsNullOrderByOrdinalAsc(
            UUID tenantId, UUID workspaceId);
}
