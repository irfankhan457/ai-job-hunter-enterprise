package com.aijobhunter.aicareercoach.infrastructure.persistence;

import com.aijobhunter.aicareercoach.application.port.CareerGoalRepositoryPort;
import com.aijobhunter.aicareercoach.domain.model.CareerGoal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class CareerGoalRepositoryAdapter implements CareerGoalRepositoryPort {

    private final SpringDataCareerGoalRepository repository;

    public CareerGoalRepositoryAdapter(SpringDataCareerGoalRepository repository) {
        this.repository = repository;
    }

    @Override
    public CareerGoal save(CareerGoal goal) {
        return repository.save(goal);
    }

    @Override
    public Optional<CareerGoal> findById(UUID tenantId, UUID workspaceId, UUID goalId) {
        return repository.findByIdAndTenantIdAndWorkspaceIdAndDeletedAtIsNull(goalId, tenantId, workspaceId);
    }

    @Override
    public List<CareerGoal> listByWorkspace(UUID tenantId, UUID workspaceId) {
        return repository.findByTenantIdAndWorkspaceIdAndDeletedAtIsNullOrderByCreatedAtDesc(tenantId, workspaceId);
    }
}
