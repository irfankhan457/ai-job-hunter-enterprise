package com.aijobhunter.analyticsdashboard.infrastructure.persistence;

import com.aijobhunter.analyticsdashboard.application.port.DashboardSnapshotRepositoryPort;
import com.aijobhunter.analyticsdashboard.domain.model.DashboardSnapshot;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class DashboardSnapshotRepositoryAdapter implements DashboardSnapshotRepositoryPort {

    private final SpringDataDashboardSnapshotRepository repository;

    public DashboardSnapshotRepositoryAdapter(SpringDataDashboardSnapshotRepository repository) {
        this.repository = repository;
    }

    @Override
    public DashboardSnapshot save(DashboardSnapshot snapshot) {
        return repository.save(snapshot);
    }

    @Override
    public Optional<DashboardSnapshot> findById(UUID tenantId, UUID snapshotId) {
        return repository.findByIdAndTenantIdAndDeletedAtIsNull(snapshotId, tenantId);
    }

    @Override
    public List<DashboardSnapshot> listByOwner(UUID tenantId, UUID ownerUserId) {
        return repository.findByTenantIdAndOwnerUserIdAndDeletedAtIsNullOrderByCreatedAtDesc(tenantId, ownerUserId);
    }
}
