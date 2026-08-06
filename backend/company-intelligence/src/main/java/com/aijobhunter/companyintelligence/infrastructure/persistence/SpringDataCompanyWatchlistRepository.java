package com.aijobhunter.companyintelligence.infrastructure.persistence;

import com.aijobhunter.companyintelligence.domain.model.CompanyWatchlistEntry;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataCompanyWatchlistRepository extends JpaRepository<CompanyWatchlistEntry, UUID> {

    Optional<CompanyWatchlistEntry> findByTenantIdAndOwnerUserIdAndCompanyId(
            UUID tenantId, UUID ownerUserId, UUID companyId);

    List<CompanyWatchlistEntry> findByTenantIdAndOwnerUserIdOrderByCreatedAtDesc(UUID tenantId, UUID ownerUserId);

    void deleteByTenantIdAndOwnerUserIdAndCompanyId(UUID tenantId, UUID ownerUserId, UUID companyId);

    boolean existsByTenantIdAndOwnerUserIdAndCompanyId(UUID tenantId, UUID ownerUserId, UUID companyId);
}
