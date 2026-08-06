package com.aijobhunter.coverletterintelligence.application.port;

import java.time.Instant;
import java.util.UUID;

/**
 * Retention-ready purge operations for history tables.
 * No scheduler is provided — callers (ops jobs / future schedulers) invoke these methods.
 */
public interface CoverLetterRetentionPort {

    int purgeReviewsOlderThan(UUID tenantId, Instant cutoff);

    int purgeAtsEvaluationsOlderThan(UUID tenantId, Instant cutoff);

    int purgeOptimizationsOlderThan(UUID tenantId, Instant cutoff);

    int purgeAiAuditsOlderThan(UUID tenantId, Instant cutoff);

    int purgeIdempotencyKeysOlderThan(UUID tenantId, Instant cutoff);
}
