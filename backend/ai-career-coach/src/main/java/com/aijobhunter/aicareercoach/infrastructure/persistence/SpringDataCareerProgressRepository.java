package com.aijobhunter.aicareercoach.infrastructure.persistence;

import com.aijobhunter.aicareercoach.domain.model.CareerProgress;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataCareerProgressRepository extends JpaRepository<CareerProgress, UUID> {

    Optional<CareerProgress> findByIdAndTenantIdAndDeletedAtIsNull(UUID id, UUID tenantId);

    List<CareerProgress> findByTenantIdAndWorkspaceIdAndDeletedAtIsNullOrderByRecordedAtDesc(
            UUID tenantId, UUID workspaceId);
}
