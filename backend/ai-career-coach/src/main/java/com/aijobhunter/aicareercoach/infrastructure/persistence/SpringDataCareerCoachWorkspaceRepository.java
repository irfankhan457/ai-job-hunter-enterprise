package com.aijobhunter.aicareercoach.infrastructure.persistence;

import com.aijobhunter.aicareercoach.domain.model.CareerCoachWorkspace;
import com.aijobhunter.aicareercoach.domain.model.CoachWorkspaceStatus;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataCareerCoachWorkspaceRepository extends JpaRepository<CareerCoachWorkspace, UUID> {

    Optional<CareerCoachWorkspace> findByIdAndTenantIdAndDeletedAtIsNull(UUID id, UUID tenantId);

    List<CareerCoachWorkspace> findByTenantIdAndOwnerUserIdAndDeletedAtIsNullOrderByUpdatedAtDesc(
            UUID tenantId, UUID ownerUserId);

    Optional<CareerCoachWorkspace> findFirstByTenantIdAndOwnerUserIdAndStatusAndDeletedAtIsNullOrderByUpdatedAtDesc(
            UUID tenantId, UUID ownerUserId, CoachWorkspaceStatus status);
}
