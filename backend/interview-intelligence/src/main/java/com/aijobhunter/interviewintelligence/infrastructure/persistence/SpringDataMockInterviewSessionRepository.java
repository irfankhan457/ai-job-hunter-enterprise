package com.aijobhunter.interviewintelligence.infrastructure.persistence;

import com.aijobhunter.interviewintelligence.domain.model.MockInterviewSession;
import com.aijobhunter.interviewintelligence.domain.model.MockSessionStatus;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SpringDataMockInterviewSessionRepository extends JpaRepository<MockInterviewSession, UUID> {

    Optional<MockInterviewSession> findByIdAndTenantIdAndDeletedAtIsNull(UUID id, UUID tenantId);

    List<MockInterviewSession> findByTenantIdAndWorkspaceIdAndDeletedAtIsNullOrderByCreatedAtDesc(
            UUID tenantId, UUID workspaceId);

    List<MockInterviewSession> findByTenantIdAndOwnerUserIdAndDeletedAtIsNullOrderByCreatedAtDesc(
            UUID tenantId, UUID ownerUserId);

    @Query(
            """
            select s from IiMockInterviewSession s
            where s.deletedAt is null
              and s.status in :statuses
              and (
                    (s.startedAt is not null and s.startedAt < :cutoff)
                 or (s.startedAt is null and s.createdAt < :cutoff)
              )
            order by coalesce(s.startedAt, s.createdAt) asc
            """)
    List<MockInterviewSession> findOpenForExpiry(
            @Param("statuses") Collection<MockSessionStatus> statuses,
            @Param("cutoff") Instant cutoff,
            Pageable pageable);
}
