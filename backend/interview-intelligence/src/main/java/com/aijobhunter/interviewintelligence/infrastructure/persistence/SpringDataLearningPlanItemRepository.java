package com.aijobhunter.interviewintelligence.infrastructure.persistence;

import com.aijobhunter.interviewintelligence.domain.model.LearningPlanItem;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataLearningPlanItemRepository extends JpaRepository<LearningPlanItem, UUID> {

    List<LearningPlanItem> findByTenantIdAndWorkspaceIdAndDeletedAtIsNullOrderByPriorityAsc(
            UUID tenantId, UUID workspaceId);

    Optional<LearningPlanItem> findByIdAndTenantIdAndDeletedAtIsNull(UUID id, UUID tenantId);
}
