package com.aijobhunter.aicareercoach.application.port;

import com.aijobhunter.aicareercoach.domain.model.CareerGoal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CareerGoalRepositoryPort {

    CareerGoal save(CareerGoal goal);

    Optional<CareerGoal> findById(UUID tenantId, UUID workspaceId, UUID goalId);

    List<CareerGoal> listByWorkspace(UUID tenantId, UUID workspaceId);
}
