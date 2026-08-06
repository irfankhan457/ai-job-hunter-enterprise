package com.aijobhunter.aicareercoach.application.port;

import com.aijobhunter.aicareercoach.domain.model.CareerCoachWorkspace;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CareerCoachWorkspaceRepositoryPort {

    CareerCoachWorkspace save(CareerCoachWorkspace workspace);

    Optional<CareerCoachWorkspace> findById(UUID tenantId, UUID workspaceId);

    List<CareerCoachWorkspace> listByOwner(UUID tenantId, UUID ownerUserId);

    Optional<CareerCoachWorkspace> findActiveByOwner(UUID tenantId, UUID ownerUserId);
}
