package com.aijobhunter.candidateintelligence.infrastructure.persistence;

import com.aijobhunter.candidateintelligence.domain.model.AiAuditEntry;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataAiAuditRepository extends JpaRepository<AiAuditEntry, UUID> {
}
