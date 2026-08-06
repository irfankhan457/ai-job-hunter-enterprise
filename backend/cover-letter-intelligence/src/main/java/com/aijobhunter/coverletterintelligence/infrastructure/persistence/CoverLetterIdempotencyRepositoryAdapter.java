package com.aijobhunter.coverletterintelligence.infrastructure.persistence;

import com.aijobhunter.coverletterintelligence.application.port.CoverLetterIdempotencyPort;
import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterIdempotencyRecord;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class CoverLetterIdempotencyRepositoryAdapter implements CoverLetterIdempotencyPort {

    private final SpringDataCoverLetterIdempotencyRepository repository;

    public CoverLetterIdempotencyRepositoryAdapter(SpringDataCoverLetterIdempotencyRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CoverLetterIdempotencyRecord> find(
            UUID tenantId, UUID ownerUserId, String operation, String idempotencyKey) {
        return repository.findByTenantIdAndOwnerUserIdAndOperationAndIdempotencyKey(
                tenantId, ownerUserId, operation, idempotencyKey);
    }

    @Override
    @Transactional
    public CoverLetterIdempotencyRecord save(CoverLetterIdempotencyRecord record) {
        return repository.save(record);
    }

    @Override
    @Transactional
    public int deleteOlderThan(UUID tenantId, Instant cutoff) {
        return repository.deleteByTenantIdAndCreatedAtBefore(tenantId, cutoff);
    }
}
