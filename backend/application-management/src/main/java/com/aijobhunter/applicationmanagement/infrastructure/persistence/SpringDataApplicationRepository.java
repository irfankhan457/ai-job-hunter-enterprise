package com.aijobhunter.applicationmanagement.infrastructure.persistence;

import com.aijobhunter.applicationmanagement.domain.model.ApplicationStatus;
import com.aijobhunter.applicationmanagement.domain.model.JobApplicationAggregate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SpringDataApplicationRepository extends JpaRepository<JobApplicationAggregate, UUID> {

    Optional<JobApplicationAggregate> findByIdAndTenantIdAndDeletedAtIsNull(UUID id, UUID tenantId);

    Optional<JobApplicationAggregate> findByTenantIdAndProfileIdAndJobIdAndDeletedAtIsNull(
            UUID tenantId, UUID profileId, UUID jobId);

    List<JobApplicationAggregate> findByTenantIdAndProfileIdAndDeletedAtIsNullOrderByUpdatedAtDesc(
            UUID tenantId, UUID profileId);

    List<JobApplicationAggregate> findByTenantIdAndOwnerUserIdAndDeletedAtIsNullOrderByUpdatedAtDesc(
            UUID tenantId, UUID ownerUserId);

    List<JobApplicationAggregate> findByTenantIdAndDeletedAtIsNullOrderByUpdatedAtDesc(UUID tenantId);

    @Query(
            """
            select a.status, count(a) from JobApplicationAggregate a
            where a.tenantId = :tenantId and a.ownerUserId = :ownerUserId and a.deletedAt is null
            group by a.status
            """)
    List<Object[]> countByStatusRaw(@Param("tenantId") UUID tenantId, @Param("ownerUserId") UUID ownerUserId);
}
