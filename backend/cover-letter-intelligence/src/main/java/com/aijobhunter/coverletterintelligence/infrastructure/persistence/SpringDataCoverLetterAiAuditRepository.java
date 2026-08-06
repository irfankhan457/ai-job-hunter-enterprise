package com.aijobhunter.coverletterintelligence.infrastructure.persistence;

import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterAiAudit;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SpringDataCoverLetterAiAuditRepository extends JpaRepository<CoverLetterAiAudit, UUID> {

    List<CoverLetterAiAudit> findByTenantIdAndWorkspaceIdOrderByCreatedAtDesc(UUID tenantId, UUID workspaceId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("delete from ClCoverLetterAiAudit a where a.tenantId = :tenantId and a.createdAt < :cutoff")
    int deleteByTenantIdAndCreatedAtBefore(@Param("tenantId") UUID tenantId, @Param("cutoff") Instant cutoff);
}
