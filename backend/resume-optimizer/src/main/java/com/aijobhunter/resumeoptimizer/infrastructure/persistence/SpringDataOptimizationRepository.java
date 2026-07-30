package com.aijobhunter.resumeoptimizer.infrastructure.persistence;

import com.aijobhunter.resumeoptimizer.domain.model.ResumeOptimizationRecord;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SpringDataOptimizationRepository extends JpaRepository<ResumeOptimizationRecord, UUID> {

    Optional<ResumeOptimizationRecord> findByIdAndTenantIdAndDeletedAtIsNull(UUID id, UUID tenantId);

    List<ResumeOptimizationRecord> findByTenantIdAndProfileIdAndDeletedAtIsNullOrderByCreatedAtDesc(
            UUID tenantId, UUID profileId);

    @Query(
            """
            select coalesce(max(r.versionNumber), 0) from ResumeOptimizationRecord r
            where r.tenantId = :tenantId and r.profileId = :profileId and r.jobId = :jobId and r.deletedAt is null
            """)
    int maxVersion(
            @Param("tenantId") UUID tenantId, @Param("profileId") UUID profileId, @Param("jobId") UUID jobId);
}
