package com.aijobhunter.coverletterintelligence.infrastructure.persistence;

import com.aijobhunter.coverletterintelligence.application.port.CoverLetterIdempotencyPort;
import com.aijobhunter.coverletterintelligence.application.port.CoverLetterRetentionPort;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Retention-ready purge implementation. No scheduler — invoke from ops/jobs later.
 */
@Component
public class CoverLetterRetentionRepositoryAdapter implements CoverLetterRetentionPort {

    private final SpringDataCoverLetterReviewRepository reviewRepository;
    private final SpringDataCoverLetterAtsEvaluationRepository atsRepository;
    private final SpringDataCoverLetterOptimizationRepository optimizationRepository;
    private final SpringDataCoverLetterAiAuditRepository auditRepository;
    private final CoverLetterIdempotencyPort idempotencyPort;

    public CoverLetterRetentionRepositoryAdapter(
            SpringDataCoverLetterReviewRepository reviewRepository,
            SpringDataCoverLetterAtsEvaluationRepository atsRepository,
            SpringDataCoverLetterOptimizationRepository optimizationRepository,
            SpringDataCoverLetterAiAuditRepository auditRepository,
            CoverLetterIdempotencyPort idempotencyPort) {
        this.reviewRepository = reviewRepository;
        this.atsRepository = atsRepository;
        this.optimizationRepository = optimizationRepository;
        this.auditRepository = auditRepository;
        this.idempotencyPort = idempotencyPort;
    }

    @Override
    @Transactional
    public int purgeReviewsOlderThan(UUID tenantId, Instant cutoff) {
        return reviewRepository.deleteByTenantIdAndCreatedAtBefore(tenantId, cutoff);
    }

    @Override
    @Transactional
    public int purgeAtsEvaluationsOlderThan(UUID tenantId, Instant cutoff) {
        return atsRepository.deleteByTenantIdAndCreatedAtBefore(tenantId, cutoff);
    }

    @Override
    @Transactional
    public int purgeOptimizationsOlderThan(UUID tenantId, Instant cutoff) {
        return optimizationRepository.deleteByTenantIdAndCreatedAtBefore(tenantId, cutoff);
    }

    @Override
    @Transactional
    public int purgeAiAuditsOlderThan(UUID tenantId, Instant cutoff) {
        return auditRepository.deleteByTenantIdAndCreatedAtBefore(tenantId, cutoff);
    }

    @Override
    @Transactional
    public int purgeIdempotencyKeysOlderThan(UUID tenantId, Instant cutoff) {
        return idempotencyPort.deleteOlderThan(tenantId, cutoff);
    }
}
