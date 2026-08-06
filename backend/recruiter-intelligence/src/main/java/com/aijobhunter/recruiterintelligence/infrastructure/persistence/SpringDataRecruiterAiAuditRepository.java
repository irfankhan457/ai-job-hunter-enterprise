package com.aijobhunter.recruiterintelligence.infrastructure.persistence;

import com.aijobhunter.recruiterintelligence.domain.model.RecruiterAiAuditEntry;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataRecruiterAiAuditRepository extends JpaRepository<RecruiterAiAuditEntry, UUID> {
}
