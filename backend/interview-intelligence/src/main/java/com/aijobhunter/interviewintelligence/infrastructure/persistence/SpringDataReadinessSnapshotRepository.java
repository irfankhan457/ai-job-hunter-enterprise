package com.aijobhunter.interviewintelligence.infrastructure.persistence;

import com.aijobhunter.interviewintelligence.domain.model.ReadinessSnapshot;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataReadinessSnapshotRepository extends JpaRepository<ReadinessSnapshot, UUID> {

    List<ReadinessSnapshot> findByTenantIdAndWorkspaceIdAndDeletedAtIsNullOrderByGeneratedAtDesc(
            UUID tenantId, UUID workspaceId);

    Optional<ReadinessSnapshot> findFirstByTenantIdAndWorkspaceIdAndDeletedAtIsNullOrderByGeneratedAtDesc(
            UUID tenantId, UUID workspaceId);
}
