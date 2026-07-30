package com.aijobhunter.candidateintelligence.application.port;

import com.aijobhunter.candidateintelligence.domain.model.AiAuditEntry;
import com.aijobhunter.candidateintelligence.domain.model.IntelligenceAnalysisRecord;
import java.util.Optional;
import java.util.UUID;

public interface AnalysisRepositoryPort {

    IntelligenceAnalysisRecord save(IntelligenceAnalysisRecord record);

    Optional<IntelligenceAnalysisRecord> findByIdAndTenant(UUID id, UUID tenantId);

    void saveAudit(AiAuditEntry entry);
}
