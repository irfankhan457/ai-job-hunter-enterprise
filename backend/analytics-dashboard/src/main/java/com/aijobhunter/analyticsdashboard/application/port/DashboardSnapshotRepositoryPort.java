package com.aijobhunter.analyticsdashboard.application.port;

import com.aijobhunter.analyticsdashboard.domain.model.DashboardSnapshot;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DashboardSnapshotRepositoryPort {

    DashboardSnapshot save(DashboardSnapshot snapshot);

    Optional<DashboardSnapshot> findById(UUID tenantId, UUID snapshotId);

    List<DashboardSnapshot> listByOwner(UUID tenantId, UUID ownerUserId);
}
