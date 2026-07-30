package com.aijobhunter.jobintelligence.infrastructure.persistence;

import com.aijobhunter.jobintelligence.domain.model.JobPosting;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataJobPostingRepository extends JpaRepository<JobPosting, UUID> {

    Optional<JobPosting> findByIdAndTenantIdAndDeletedAtIsNull(UUID id, UUID tenantId);

    List<JobPosting> findByTenantIdAndIdInAndDeletedAtIsNull(UUID tenantId, Collection<UUID> ids);

    Optional<JobPosting> findByTenantIdAndContentHashAndDeletedAtIsNull(UUID tenantId, String contentHash);

    List<JobPosting> findByTenantIdAndDeletedAtIsNullOrderByCreatedAtDesc(UUID tenantId);
}
