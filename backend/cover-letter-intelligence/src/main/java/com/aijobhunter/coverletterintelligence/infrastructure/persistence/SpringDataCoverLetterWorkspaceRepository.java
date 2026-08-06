package com.aijobhunter.coverletterintelligence.infrastructure.persistence;

import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterWorkspace;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataCoverLetterWorkspaceRepository extends JpaRepository<CoverLetterWorkspace, UUID> {

    Optional<CoverLetterWorkspace> findByIdAndTenantIdAndDeletedAtIsNull(UUID id, UUID tenantId);

    List<CoverLetterWorkspace> findByTenantIdAndOwnerUserIdAndDeletedAtIsNullOrderByUpdatedAtDesc(
            UUID tenantId, UUID ownerUserId);

    Page<CoverLetterWorkspace> findByTenantIdAndOwnerUserIdAndDeletedAtIsNull(
            UUID tenantId, UUID ownerUserId, Pageable pageable);

    Optional<CoverLetterWorkspace>
            findFirstByTenantIdAndOwnerUserIdAndProfileIdAndJobIdAndDeletedAtIsNullOrderByUpdatedAtDesc(
                    UUID tenantId, UUID ownerUserId, UUID profileId, UUID jobId);
}
