package com.aijobhunter.companyintelligence.infrastructure.persistence;

import com.aijobhunter.companyintelligence.domain.model.CompanyApplicationLink;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataCompanyApplicationLinkRepository extends JpaRepository<CompanyApplicationLink, UUID> {

    Optional<CompanyApplicationLink> findByTenantIdAndCompanyIdAndApplicationId(
            UUID tenantId, UUID companyId, UUID applicationId);

    List<CompanyApplicationLink> findByTenantIdAndCompanyIdOrderByCreatedAtDesc(UUID tenantId, UUID companyId);

    void deleteByTenantIdAndCompanyIdAndApplicationId(UUID tenantId, UUID companyId, UUID applicationId);
}
