package com.aijobhunter.analyticsdashboard.infrastructure.persistence;

import com.aijobhunter.analyticsdashboard.domain.model.DashboardSnapshot;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataDashboardSnapshotRepository extends JpaRepository<DashboardSnapshot, UUID> {

    Optional<DashboardSnapshot> findByIdAndTenantIdAndDeletedAtIsNull(UUID id, UUID tenantId);

    List<DashboardSnapshot> findByTenantIdAndOwnerUserIdAndDeletedAtIsNullOrderByCreatedAtDesc(
            UUID tenantId, UUID ownerUserId);
}
