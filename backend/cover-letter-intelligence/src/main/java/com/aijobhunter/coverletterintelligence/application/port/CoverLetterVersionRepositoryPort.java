package com.aijobhunter.coverletterintelligence.application.port;

import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterVersion;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CoverLetterVersionRepositoryPort {

    CoverLetterVersion save(CoverLetterVersion version);

    Optional<CoverLetterVersion> findById(UUID tenantId, UUID versionId);

    List<CoverLetterVersion> listByWorkspace(UUID tenantId, UUID workspaceId);

    Page<CoverLetterVersion> pageByWorkspace(UUID tenantId, UUID workspaceId, Pageable pageable);

    Page<CoverLetterVersion> pageGeneratedByWorkspace(UUID tenantId, UUID workspaceId, Pageable pageable);

    Optional<CoverLetterVersion> findByWorkspaceAndNumber(UUID tenantId, UUID workspaceId, int versionNumber);

    long countByWorkspace(UUID tenantId, UUID workspaceId);

    long countAllVersionsForOwner(UUID tenantId, UUID ownerUserId);
}
