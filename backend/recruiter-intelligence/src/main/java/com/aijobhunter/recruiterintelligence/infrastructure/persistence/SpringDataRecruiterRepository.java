package com.aijobhunter.recruiterintelligence.infrastructure.persistence;

import com.aijobhunter.recruiterintelligence.domain.model.RecruiterContact;
import com.aijobhunter.recruiterintelligence.domain.model.RecruiterStatus;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SpringDataRecruiterRepository extends JpaRepository<RecruiterContact, UUID> {

    Optional<RecruiterContact> findByIdAndTenantIdAndDeletedAtIsNull(UUID id, UUID tenantId);

    List<RecruiterContact> findByTenantIdAndOwnerUserIdAndDeletedAtIsNullOrderByUpdatedAtDesc(
            UUID tenantId, UUID ownerUserId);

    Optional<RecruiterContact> findByTenantIdAndOwnerUserIdAndEmailNormAndDeletedAtIsNull(
            UUID tenantId, UUID ownerUserId, String emailNorm);

    long countByTenantIdAndOwnerUserIdAndDeletedAtIsNull(UUID tenantId, UUID ownerUserId);

    long countByTenantIdAndOwnerUserIdAndStatusAndDeletedAtIsNull(
            UUID tenantId, UUID ownerUserId, RecruiterStatus status);

    @Query(
            """
            select avg(r.relationshipScore) from RiRecruiterContact r
            where r.tenantId = :tenantId and r.ownerUserId = :ownerUserId and r.deletedAt is null
            """)
    Double averageRelationshipScore(@Param("tenantId") UUID tenantId, @Param("ownerUserId") UUID ownerUserId);

    @Query(
            """
            select r from RiRecruiterContact r
            where r.tenantId = :tenantId and r.ownerUserId = :ownerUserId and r.deletedAt is null
              and (lower(r.fullName) like lower(concat('%', :q, '%'))
                   or lower(coalesce(r.email, '')) like lower(concat('%', :q, '%'))
                   or lower(coalesce(r.title, '')) like lower(concat('%', :q, '%'))
                   or lower(coalesce(r.companyNameSnapshot, '')) like lower(concat('%', :q, '%')))
            order by r.updatedAt desc
            """)
    List<RecruiterContact> search(
            @Param("tenantId") UUID tenantId, @Param("ownerUserId") UUID ownerUserId, @Param("q") String q);
}
