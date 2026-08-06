package com.aijobhunter.aicareercoach.infrastructure.persistence;

import com.aijobhunter.aicareercoach.application.port.CareerActionItemRepositoryPort;
import com.aijobhunter.aicareercoach.domain.model.CareerActionItem;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class CareerActionItemRepositoryAdapter implements CareerActionItemRepositoryPort {

    private final SpringDataCareerActionItemRepository repository;

    public CareerActionItemRepositoryAdapter(SpringDataCareerActionItemRepository repository) {
        this.repository = repository;
    }

    @Override
    public CareerActionItem save(CareerActionItem item) {
        return repository.save(item);
    }

    @Override
    public Optional<CareerActionItem> findById(UUID tenantId, UUID workspaceId, UUID actionId) {
        return repository.findByIdAndTenantIdAndWorkspaceIdAndDeletedAtIsNull(actionId, tenantId, workspaceId);
    }

    @Override
    public List<CareerActionItem> listByWorkspace(UUID tenantId, UUID workspaceId) {
        return repository.findByTenantIdAndWorkspaceIdAndDeletedAtIsNullOrderByOrdinalAsc(tenantId, workspaceId);
    }
}
