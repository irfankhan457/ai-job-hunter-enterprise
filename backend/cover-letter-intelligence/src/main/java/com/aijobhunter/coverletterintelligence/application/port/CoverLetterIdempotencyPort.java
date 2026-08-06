package com.aijobhunter.coverletterintelligence.application.port;

import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterIdempotencyRecord;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface CoverLetterIdempotencyPort {

    Optional<CoverLetterIdempotencyRecord> find(
            UUID tenantId, UUID ownerUserId, String operation, String idempotencyKey);

    CoverLetterIdempotencyRecord save(CoverLetterIdempotencyRecord record);

    /** Retention-ready purge of expired idempotency keys. */
    int deleteOlderThan(UUID tenantId, Instant cutoff);
}
