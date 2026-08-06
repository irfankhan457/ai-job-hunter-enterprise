package com.aijobhunter.companyintelligence.infrastructure.persistence;

import com.aijobhunter.companyintelligence.domain.model.CompanyProfile;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SpringDataCompanyRepository extends JpaRepository<CompanyProfile, UUID> {

    Optional<CompanyProfile> findByIdAndTenantIdAndDeletedAtIsNull(UUID id, UUID tenantId);

    List<CompanyProfile> findByTenantIdAndOwnerUserIdAndDeletedAtIsNullOrderByUpdatedAtDesc(
            UUID tenantId, UUID ownerUserId);

    @Query(
            """
            select c from CoCompanyProfile c
            where c.tenantId = :tenantId and c.ownerUserId = :ownerUserId and c.deletedAt is null
              and (lower(c.name) like lower(concat('%', :q, '%'))
                   or lower(coalesce(c.domain, '')) like lower(concat('%', :q, '%'))
                   or lower(coalesce(c.industry, '')) like lower(concat('%', :q, '%')))
            order by c.updatedAt desc
            """)
    List<CompanyProfile> search(
            @Param("tenantId") UUID tenantId, @Param("ownerUserId") UUID ownerUserId, @Param("q") String q);
}
