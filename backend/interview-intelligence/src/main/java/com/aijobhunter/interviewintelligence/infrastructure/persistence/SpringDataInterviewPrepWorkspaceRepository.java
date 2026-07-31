package com.aijobhunter.interviewintelligence.infrastructure.persistence;

import com.aijobhunter.interviewintelligence.domain.model.InterviewPrepWorkspace;
import com.aijobhunter.interviewintelligence.domain.model.PrepWorkspaceStatus;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SpringDataInterviewPrepWorkspaceRepository extends JpaRepository<InterviewPrepWorkspace, UUID> {

    Optional<InterviewPrepWorkspace> findByIdAndTenantIdAndDeletedAtIsNull(UUID id, UUID tenantId);

    Optional<InterviewPrepWorkspace> findFirstByTenantIdAndProfileIdAndJobIdAndDeletedAtIsNullAndStatusNotOrderByUpdatedAtDesc(
            UUID tenantId, UUID profileId, UUID jobId, PrepWorkspaceStatus excludedStatus);

    List<InterviewPrepWorkspace> findByTenantIdAndOwnerUserIdAndDeletedAtIsNullOrderByUpdatedAtDesc(
            UUID tenantId, UUID ownerUserId);

    @Query(
            """
            select w from IiInterviewPrepWorkspace w
            where w.deletedAt is null
              and w.status <> com.aijobhunter.interviewintelligence.domain.model.PrepWorkspaceStatus.ARCHIVED
              and w.updatedAt >= :since
            order by w.updatedAt desc
            """)
    List<InterviewPrepWorkspace> findActiveUpdatedSince(@Param("since") Instant since, Pageable pageable);
}
