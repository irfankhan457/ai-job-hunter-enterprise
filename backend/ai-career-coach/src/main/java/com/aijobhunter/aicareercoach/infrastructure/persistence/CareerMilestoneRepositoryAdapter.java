package com.aijobhunter.aicareercoach.infrastructure.persistence;

import com.aijobhunter.aicareercoach.application.port.CareerMilestoneRepositoryPort;
import com.aijobhunter.aicareercoach.domain.model.CareerMilestone;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class CareerMilestoneRepositoryAdapter implements CareerMilestoneRepositoryPort {

    private final SpringDataCareerMilestoneRepository repository;

    public CareerMilestoneRepositoryAdapter(SpringDataCareerMilestoneRepository repository) {
        this.repository = repository;
    }

    @Override
    public CareerMilestone save(CareerMilestone milestone) {
        return repository.save(milestone);
    }

    @Override
    public Optional<CareerMilestone> findById(UUID tenantId, UUID milestoneId) {
        return repository.findByIdAndTenantIdAndDeletedAtIsNull(milestoneId, tenantId);
    }

    @Override
    public List<CareerMilestone> listByRoadmap(UUID tenantId, UUID roadmapId) {
        return repository.findByTenantIdAndRoadmapIdAndDeletedAtIsNullOrderByOrdinalAsc(tenantId, roadmapId);
    }

    @Override
    public List<CareerMilestone> listByWorkspace(UUID tenantId, UUID workspaceId) {
        return repository.findByTenantIdAndWorkspaceIdAndDeletedAtIsNullOrderByOrdinalAsc(tenantId, workspaceId);
    }
}
