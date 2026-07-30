package com.aijobhunter.candidateintelligence.infrastructure.persistence;

import com.aijobhunter.candidateintelligence.application.port.AnalysisRepositoryPort;
import com.aijobhunter.candidateintelligence.domain.model.AiAuditEntry;
import com.aijobhunter.candidateintelligence.domain.model.IntelligenceAnalysisRecord;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class AnalysisRepositoryAdapter implements AnalysisRepositoryPort {

    private final SpringDataAnalysisRepository analyses;
    private final SpringDataAiAuditRepository audits;

    public AnalysisRepositoryAdapter(
            SpringDataAnalysisRepository analyses, SpringDataAiAuditRepository audits) {
        this.analyses = analyses;
        this.audits = audits;
    }

    @Override
    public IntelligenceAnalysisRecord save(IntelligenceAnalysisRecord record) {
        return analyses.save(record);
    }

    @Override
    public Optional<IntelligenceAnalysisRecord> findByIdAndTenant(UUID id, UUID tenantId) {
        return analyses.findByIdAndTenantIdAndDeletedAtIsNull(id, tenantId);
    }

    @Override
    public void saveAudit(AiAuditEntry entry) {
        audits.save(entry);
    }
}
