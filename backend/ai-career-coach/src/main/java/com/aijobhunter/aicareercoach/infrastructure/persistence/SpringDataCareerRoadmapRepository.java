package com.aijobhunter.aicareercoach.infrastructure.persistence;

import com.aijobhunter.aicareercoach.domain.model.CareerRoadmap;
import com.aijobhunter.aicareercoach.domain.model.RoadmapStatus;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataCareerRoadmapRepository extends JpaRepository<CareerRoadmap, UUID> {

    Optional<CareerRoadmap> findByIdAndTenantIdAndWorkspaceIdAndDeletedAtIsNull(
            UUID id, UUID tenantId, UUID workspaceId);

    List<CareerRoadmap> findByTenantIdAndWorkspaceIdAndDeletedAtIsNullOrderByVersionNumberDesc(
            UUID tenantId, UUID workspaceId);

    Optional<CareerRoadmap> findFirstByTenantIdAndWorkspaceIdAndStatusAndDeletedAtIsNullOrderByVersionNumberDesc(
            UUID tenantId, UUID workspaceId, RoadmapStatus status);
}
