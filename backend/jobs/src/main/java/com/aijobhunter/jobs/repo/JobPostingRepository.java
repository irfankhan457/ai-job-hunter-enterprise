package com.aijobhunter.jobs.repo;

import com.aijobhunter.jobs.domain.JobPosting;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface JobPostingRepository extends JpaRepository<JobPosting, UUID> {

    Optional<JobPosting> findByIdAndTenantIdAndDeletedAtIsNull(UUID id, UUID tenantId);

    Optional<JobPosting> findByTenantIdAndContentHashAndDeletedAtIsNull(UUID tenantId, String contentHash);

    Optional<JobPosting> findByTenantIdAndExternalIdAndDeletedAtIsNull(UUID tenantId, String externalId);

    List<JobPosting> findByTenantIdAndActiveTrueAndDeletedAtIsNull(UUID tenantId);

    List<JobPosting> findByTenantIdAndIdInAndDeletedAtIsNull(UUID tenantId, Collection<UUID> ids);

    @Query("""
            select j from JobPosting j
            where j.tenantId = :tenantId
              and j.deletedAt is null
              and j.active = true
              and (:q is null or lower(j.title) like lower(concat('%', cast(:q as string), '%'))
                   or lower(j.company) like lower(concat('%', cast(:q as string), '%'))
                   or lower(j.description) like lower(concat('%', cast(:q as string), '%')))
              and (:remote is null or j.remoteAllowed = :remote)
              and (:location is null or lower(j.location) like lower(concat('%', cast(:location as string), '%')))
            order by j.createdAt desc
            """)
    Page<JobPosting> search(UUID tenantId, String q, Boolean remote, String location, Pageable pageable);
}
