package com.aijobhunter.coverletterintelligence.infrastructure.persistence;

import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterIdempotencyRecord;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SpringDataCoverLetterIdempotencyRepository
        extends JpaRepository<CoverLetterIdempotencyRecord, UUID> {

    Optional<CoverLetterIdempotencyRecord>
            findByTenantIdAndOwnerUserIdAndOperationAndIdempotencyKey(
                    UUID tenantId, UUID ownerUserId, String operation, String idempotencyKey);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("delete from ClCoverLetterIdempotency r where r.tenantId = :tenantId and r.createdAt < :cutoff")
    int deleteByTenantIdAndCreatedAtBefore(@Param("tenantId") UUID tenantId, @Param("cutoff") Instant cutoff);
}
