package com.aijobhunter.documentplatform.infrastructure.persistence;

import com.aijobhunter.documentplatform.domain.model.DocumentAuditEntry;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataDocumentAuditRepository extends JpaRepository<DocumentAuditEntry, UUID> {
}
