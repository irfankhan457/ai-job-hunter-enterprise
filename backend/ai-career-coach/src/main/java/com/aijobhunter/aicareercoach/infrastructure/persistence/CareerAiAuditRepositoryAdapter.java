package com.aijobhunter.aicareercoach.infrastructure.persistence;

import com.aijobhunter.aicareercoach.application.port.CareerAiAuditRepositoryPort;
import com.aijobhunter.aicareercoach.domain.model.CareerAiAuditEntry;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class CareerAiAuditRepositoryAdapter implements CareerAiAuditRepositoryPort {

    private final SpringDataCareerAiAuditRepository repository;

    public CareerAiAuditRepositoryAdapter(SpringDataCareerAiAuditRepository repository) {
        this.repository = repository;
    }

    @Override
    public CareerAiAuditEntry save(CareerAiAuditEntry entry) {
        return repository.save(entry);
    }

    @Override
    public List<CareerAiAuditEntry> listByWorkspace(UUID tenantId, UUID workspaceId) {
        return repository.findByTenantIdAndWorkspaceIdOrderByCreatedAtDesc(tenantId, workspaceId);
    }
}
