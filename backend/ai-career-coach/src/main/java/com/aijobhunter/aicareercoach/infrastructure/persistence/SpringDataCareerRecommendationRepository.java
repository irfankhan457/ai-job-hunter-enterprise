package com.aijobhunter.aicareercoach.infrastructure.persistence;

import com.aijobhunter.aicareercoach.domain.model.CareerRecommendation;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataCareerRecommendationRepository extends JpaRepository<CareerRecommendation, UUID> {

    Optional<CareerRecommendation> findByIdAndTenantIdAndWorkspaceIdAndDeletedAtIsNull(
            UUID id, UUID tenantId, UUID workspaceId);

    List<CareerRecommendation> findByTenantIdAndWorkspaceIdAndDeletedAtIsNullOrderByCreatedAtDesc(
            UUID tenantId, UUID workspaceId);
}
