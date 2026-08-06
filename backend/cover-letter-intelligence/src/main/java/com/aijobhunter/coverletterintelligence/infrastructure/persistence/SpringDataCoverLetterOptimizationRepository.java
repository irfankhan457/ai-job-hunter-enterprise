package com.aijobhunter.coverletterintelligence.infrastructure.persistence;

import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterOptimization;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SpringDataCoverLetterOptimizationRepository extends JpaRepository<CoverLetterOptimization, UUID> {

    Optional<CoverLetterOptimization> findByIdAndTenantIdAndDeletedAtIsNull(UUID id, UUID tenantId);

    Optional<CoverLetterOptimization> findFirstByTenantIdAndWorkspaceIdAndDeletedAtIsNullOrderByCreatedAtDesc(
            UUID tenantId, UUID workspaceId);

    List<CoverLetterOptimization> findByTenantIdAndWorkspaceIdAndDeletedAtIsNullOrderByCreatedAtDesc(
            UUID tenantId, UUID workspaceId);

    Page<CoverLetterOptimization> findByTenantIdAndWorkspaceIdAndDeletedAtIsNull(
            UUID tenantId, UUID workspaceId, Pageable pageable);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("delete from ClCoverLetterOptimization o where o.tenantId = :tenantId and o.createdAt < :cutoff")
    int deleteByTenantIdAndCreatedAtBefore(@Param("tenantId") UUID tenantId, @Param("cutoff") Instant cutoff);
}
