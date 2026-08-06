package com.aijobhunter.aicareercoach.infrastructure.persistence;

import com.aijobhunter.aicareercoach.application.port.CareerCoachWorkspaceRepositoryPort;
import com.aijobhunter.aicareercoach.domain.model.CareerCoachWorkspace;
import com.aijobhunter.aicareercoach.domain.model.CoachWorkspaceStatus;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class CareerCoachWorkspaceRepositoryAdapter implements CareerCoachWorkspaceRepositoryPort {

    private final SpringDataCareerCoachWorkspaceRepository repository;

    public CareerCoachWorkspaceRepositoryAdapter(SpringDataCareerCoachWorkspaceRepository repository) {
        this.repository = repository;
    }

    @Override
    public CareerCoachWorkspace save(CareerCoachWorkspace workspace) {
        return repository.save(workspace);
    }

    @Override
    public Optional<CareerCoachWorkspace> findById(UUID tenantId, UUID workspaceId) {
        return repository.findByIdAndTenantIdAndDeletedAtIsNull(workspaceId, tenantId);
    }

    @Override
    public List<CareerCoachWorkspace> listByOwner(UUID tenantId, UUID ownerUserId) {
        return repository.findByTenantIdAndOwnerUserIdAndDeletedAtIsNullOrderByUpdatedAtDesc(tenantId, ownerUserId);
    }

    @Override
    public Optional<CareerCoachWorkspace> findActiveByOwner(UUID tenantId, UUID ownerUserId) {
        return repository.findFirstByTenantIdAndOwnerUserIdAndStatusAndDeletedAtIsNullOrderByUpdatedAtDesc(
                tenantId, ownerUserId, CoachWorkspaceStatus.ACTIVE);
    }
}
