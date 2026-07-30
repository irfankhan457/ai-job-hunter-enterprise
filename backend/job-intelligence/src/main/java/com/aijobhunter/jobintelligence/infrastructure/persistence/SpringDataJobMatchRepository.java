package com.aijobhunter.jobintelligence.infrastructure.persistence;

import com.aijobhunter.jobintelligence.domain.model.JobMatch;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SpringDataJobMatchRepository extends JpaRepository<JobMatch, UUID> {

    List<JobMatch> findByTenantIdAndProfileIdAndDeletedAtIsNullOrderByRankPositionAsc(
            UUID tenantId, UUID profileId);

    List<JobMatch> findByTenantIdAndProfileIdAndDeletedAtIsNull(UUID tenantId, UUID profileId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(
            """
            update JiJobMatch m
            set m.deletedAt = :now, m.updatedAt = :now
            where m.tenantId = :tenantId and m.profileId = :profileId and m.deletedAt is null
            """)
    int softDeleteByProfile(
            @Param("tenantId") UUID tenantId, @Param("profileId") UUID profileId, @Param("now") Instant now);
}
