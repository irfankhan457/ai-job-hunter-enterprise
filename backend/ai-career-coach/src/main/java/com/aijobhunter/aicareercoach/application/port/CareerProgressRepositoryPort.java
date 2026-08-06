package com.aijobhunter.aicareercoach.application.port;

import com.aijobhunter.aicareercoach.domain.model.CareerProgress;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CareerProgressRepositoryPort {

    CareerProgress save(CareerProgress progress);

    Optional<CareerProgress> findById(UUID tenantId, UUID progressId);

    List<CareerProgress> listByWorkspace(UUID tenantId, UUID workspaceId);
}
