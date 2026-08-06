package com.aijobhunter.aicareercoach.application.port;

import com.aijobhunter.aicareercoach.domain.model.CareerRoadmap;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CareerRoadmapRepositoryPort {

    CareerRoadmap save(CareerRoadmap roadmap);

    Optional<CareerRoadmap> findById(UUID tenantId, UUID workspaceId, UUID roadmapId);

    List<CareerRoadmap> listByWorkspace(UUID tenantId, UUID workspaceId);

    Optional<CareerRoadmap> findLatestActive(UUID tenantId, UUID workspaceId);
}
