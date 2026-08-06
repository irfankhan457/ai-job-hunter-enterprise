package com.aijobhunter.aicareercoach.infrastructure.persistence;

import com.aijobhunter.aicareercoach.application.port.CareerRoadmapRepositoryPort;
import com.aijobhunter.aicareercoach.domain.model.CareerRoadmap;
import com.aijobhunter.aicareercoach.domain.model.RoadmapStatus;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class CareerRoadmapRepositoryAdapter implements CareerRoadmapRepositoryPort {

    private final SpringDataCareerRoadmapRepository repository;

    public CareerRoadmapRepositoryAdapter(SpringDataCareerRoadmapRepository repository) {
        this.repository = repository;
    }

    @Override
    public CareerRoadmap save(CareerRoadmap roadmap) {
        return repository.save(roadmap);
    }

    @Override
    public Optional<CareerRoadmap> findById(UUID tenantId, UUID workspaceId, UUID roadmapId) {
        return repository.findByIdAndTenantIdAndWorkspaceIdAndDeletedAtIsNull(roadmapId, tenantId, workspaceId);
    }

    @Override
    public List<CareerRoadmap> listByWorkspace(UUID tenantId, UUID workspaceId) {
        return repository.findByTenantIdAndWorkspaceIdAndDeletedAtIsNullOrderByVersionNumberDesc(
                tenantId, workspaceId);
    }

    @Override
    public Optional<CareerRoadmap> findLatestActive(UUID tenantId, UUID workspaceId) {
        return repository.findFirstByTenantIdAndWorkspaceIdAndStatusAndDeletedAtIsNullOrderByVersionNumberDesc(
                tenantId, workspaceId, RoadmapStatus.ACTIVE);
    }
}
