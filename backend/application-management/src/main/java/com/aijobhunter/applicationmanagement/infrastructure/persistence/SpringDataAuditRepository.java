package com.aijobhunter.applicationmanagement.infrastructure.persistence;

import com.aijobhunter.applicationmanagement.domain.model.ApplicationAuditEntry;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataAuditRepository extends JpaRepository<ApplicationAuditEntry, UUID> {
}
