package com.aijobhunter.coverletterintelligence.infrastructure.persistence;

import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterVersion;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SpringDataCoverLetterVersionRepository extends JpaRepository<CoverLetterVersion, UUID> {

    Optional<CoverLetterVersion> findByIdAndTenantIdAndDeletedAtIsNull(UUID id, UUID tenantId);

    List<CoverLetterVersion> findByTenantIdAndWorkspaceIdAndDeletedAtIsNullOrderByVersionNumberDesc(
            UUID tenantId, UUID workspaceId);

    Page<CoverLetterVersion> findByTenantIdAndWorkspaceIdAndDeletedAtIsNull(
            UUID tenantId, UUID workspaceId, Pageable pageable);

    Page<CoverLetterVersion> findByTenantIdAndWorkspaceIdAndSourceIgnoreCaseAndDeletedAtIsNull(
            UUID tenantId, UUID workspaceId, String source, Pageable pageable);

    Optional<CoverLetterVersion> findByTenantIdAndWorkspaceIdAndVersionNumberAndDeletedAtIsNull(
            UUID tenantId, UUID workspaceId, int versionNumber);

    long countByTenantIdAndWorkspaceIdAndDeletedAtIsNull(UUID tenantId, UUID workspaceId);

    @Query(
            """
            select count(v) from ClCoverLetterVersion v
            where v.tenantId = :tenantId
              and v.deletedAt is null
              and v.workspaceId in (
                  select w.id from ClCoverLetterWorkspace w
                  where w.tenantId = :tenantId
                    and w.ownerUserId = :ownerUserId
                    and w.deletedAt is null
              )
            """)
    long countAllVersionsForOwner(@Param("tenantId") UUID tenantId, @Param("ownerUserId") UUID ownerUserId);
}
