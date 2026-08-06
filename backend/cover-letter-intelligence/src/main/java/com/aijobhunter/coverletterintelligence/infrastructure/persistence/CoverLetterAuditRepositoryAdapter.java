package com.aijobhunter.coverletterintelligence.infrastructure.persistence;

import com.aijobhunter.coverletterintelligence.application.port.CoverLetterAuditRepositoryPort;
import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterAiAudit;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class CoverLetterAuditRepositoryAdapter implements CoverLetterAuditRepositoryPort {

    private final SpringDataCoverLetterAiAuditRepository repository;

    public CoverLetterAuditRepositoryAdapter(SpringDataCoverLetterAiAuditRepository repository) {
        this.repository = repository;
    }

    @Override
    public CoverLetterAiAudit save(CoverLetterAiAudit entry) {
        return repository.save(entry);
    }

    @Override
    public List<CoverLetterAiAudit> listByWorkspace(UUID tenantId, UUID workspaceId) {
        return repository.findByTenantIdAndWorkspaceIdOrderByCreatedAtDesc(tenantId, workspaceId);
    }
}
