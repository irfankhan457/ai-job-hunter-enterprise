package com.aijobhunter.jobs.repo;

import com.aijobhunter.jobs.domain.JobSource;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobSourceRepository extends JpaRepository<JobSource, UUID> {
    List<JobSource> findByTenantIdAndDeletedAtIsNullOrderByCreatedAtDesc(UUID tenantId);

    Optional<JobSource> findByIdAndTenantIdAndDeletedAtIsNull(UUID id, UUID tenantId);
}
