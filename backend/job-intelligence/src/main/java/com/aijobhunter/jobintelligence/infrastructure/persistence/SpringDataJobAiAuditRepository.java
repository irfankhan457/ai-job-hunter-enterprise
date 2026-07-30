package com.aijobhunter.jobintelligence.infrastructure.persistence;

import com.aijobhunter.jobintelligence.domain.model.JobAiAuditEntry;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataJobAiAuditRepository extends JpaRepository<JobAiAuditEntry, UUID> {
}
