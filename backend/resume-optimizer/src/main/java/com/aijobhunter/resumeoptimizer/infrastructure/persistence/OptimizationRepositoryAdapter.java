package com.aijobhunter.resumeoptimizer.infrastructure.persistence;

import com.aijobhunter.resumeoptimizer.application.port.OptimizationRepositoryPort;
import com.aijobhunter.resumeoptimizer.domain.model.OptimizationAiAuditEntry;
import com.aijobhunter.resumeoptimizer.domain.model.ResumeOptimizationRecord;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class OptimizationRepositoryAdapter implements OptimizationRepositoryPort {

    private final SpringDataOptimizationRepository optimizations;
    private final SpringDataOptimizationAiAuditRepository audits;

    public OptimizationRepositoryAdapter(
            SpringDataOptimizationRepository optimizations, SpringDataOptimizationAiAuditRepository audits) {
        this.optimizations = optimizations;
        this.audits = audits;
    }

    @Override
    public ResumeOptimizationRecord save(ResumeOptimizationRecord record) {
        return optimizations.save(record);
    }

    @Override
    public Optional<ResumeOptimizationRecord> findByIdAndTenant(UUID id, UUID tenantId) {
        return optimizations.findByIdAndTenantIdAndDeletedAtIsNull(id, tenantId);
    }

    @Override
    public List<ResumeOptimizationRecord> findHistoryByProfile(UUID tenantId, UUID profileId) {
        return optimizations.findByTenantIdAndProfileIdAndDeletedAtIsNullOrderByCreatedAtDesc(tenantId, profileId);
    }

    @Override
    public int nextVersionNumber(UUID tenantId, UUID profileId, UUID jobId) {
        return optimizations.maxVersion(tenantId, profileId, jobId) + 1;
    }

    @Override
    public void saveAudit(OptimizationAiAuditEntry entry) {
        audits.save(entry);
    }
}
