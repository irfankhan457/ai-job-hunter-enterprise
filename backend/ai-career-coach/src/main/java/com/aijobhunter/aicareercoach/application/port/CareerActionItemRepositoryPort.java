package com.aijobhunter.aicareercoach.application.port;

import com.aijobhunter.aicareercoach.domain.model.CareerActionItem;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CareerActionItemRepositoryPort {

    CareerActionItem save(CareerActionItem item);

    Optional<CareerActionItem> findById(UUID tenantId, UUID workspaceId, UUID actionId);

    List<CareerActionItem> listByWorkspace(UUID tenantId, UUID workspaceId);
}
