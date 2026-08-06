package com.aijobhunter.companyintelligence.infrastructure.persistence;

import com.aijobhunter.companyintelligence.domain.model.CompanyJobLink;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataCompanyJobLinkRepository extends JpaRepository<CompanyJobLink, UUID> {

    Optional<CompanyJobLink> findByTenantIdAndCompanyIdAndJobId(UUID tenantId, UUID companyId, UUID jobId);

    List<CompanyJobLink> findByTenantIdAndCompanyIdOrderByCreatedAtDesc(UUID tenantId, UUID companyId);

    void deleteByTenantIdAndCompanyIdAndJobId(UUID tenantId, UUID companyId, UUID jobId);
}
