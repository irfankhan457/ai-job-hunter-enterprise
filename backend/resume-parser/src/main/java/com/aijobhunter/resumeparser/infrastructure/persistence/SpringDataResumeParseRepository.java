package com.aijobhunter.resumeparser.infrastructure.persistence;

import com.aijobhunter.resumeparser.domain.model.ResumeParseRecord;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataResumeParseRepository extends JpaRepository<ResumeParseRecord, UUID> {

    Optional<ResumeParseRecord> findByIdAndTenantIdAndDeletedAtIsNull(UUID id, UUID tenantId);
}
