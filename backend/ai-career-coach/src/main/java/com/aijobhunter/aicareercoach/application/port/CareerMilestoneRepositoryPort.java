package com.aijobhunter.aicareercoach.application.port;

import com.aijobhunter.aicareercoach.domain.model.CareerMilestone;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CareerMilestoneRepositoryPort {

    CareerMilestone save(CareerMilestone milestone);

    Optional<CareerMilestone> findById(UUID tenantId, UUID milestoneId);

    List<CareerMilestone> listByRoadmap(UUID tenantId, UUID roadmapId);

    List<CareerMilestone> listByWorkspace(UUID tenantId, UUID workspaceId);
}
