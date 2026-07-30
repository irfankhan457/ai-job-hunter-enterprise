package com.aijobhunter.resumeoptimizer.application.port;

import com.aijobhunter.resumeoptimizer.domain.model.OptimizationAiAuditEntry;
import com.aijobhunter.resumeoptimizer.domain.model.ResumeOptimizationRecord;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OptimizationRepositoryPort {

    ResumeOptimizationRecord save(ResumeOptimizationRecord record);

    Optional<ResumeOptimizationRecord> findByIdAndTenant(UUID id, UUID tenantId);

    List<ResumeOptimizationRecord> findHistoryByProfile(UUID tenantId, UUID profileId);

    int nextVersionNumber(UUID tenantId, UUID profileId, UUID jobId);

    void saveAudit(OptimizationAiAuditEntry entry);
}
