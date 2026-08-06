package com.aijobhunter.companyintelligence.infrastructure.persistence;

import com.aijobhunter.companyintelligence.domain.model.CompanyAiAuditEntry;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataCompanyAiAuditRepository extends JpaRepository<CompanyAiAuditEntry, UUID> {
}
