package com.aijobhunter.aicareercoach.infrastructure.persistence;

import com.aijobhunter.aicareercoach.application.port.CareerProgressRepositoryPort;
import com.aijobhunter.aicareercoach.domain.model.CareerProgress;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class CareerProgressRepositoryAdapter implements CareerProgressRepositoryPort {

    private final SpringDataCareerProgressRepository repository;

    public CareerProgressRepositoryAdapter(SpringDataCareerProgressRepository repository) {
        this.repository = repository;
    }

    @Override
    public CareerProgress save(CareerProgress progress) {
        return repository.save(progress);
    }

    @Override
    public Optional<CareerProgress> findById(UUID tenantId, UUID progressId) {
        return repository.findByIdAndTenantIdAndDeletedAtIsNull(progressId, tenantId);
    }

    @Override
    public List<CareerProgress> listByWorkspace(UUID tenantId, UUID workspaceId) {
        return repository.findByTenantIdAndWorkspaceIdAndDeletedAtIsNullOrderByRecordedAtDesc(tenantId, workspaceId);
    }
}
