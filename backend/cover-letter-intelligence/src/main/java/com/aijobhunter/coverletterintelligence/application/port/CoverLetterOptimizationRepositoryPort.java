package com.aijobhunter.coverletterintelligence.application.port;

import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterOptimization;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CoverLetterOptimizationRepositoryPort {

    CoverLetterOptimization save(CoverLetterOptimization optimization);

    Optional<CoverLetterOptimization> findById(UUID tenantId, UUID optimizationId);

    Optional<CoverLetterOptimization> findLatestByWorkspace(UUID tenantId, UUID workspaceId);

    List<CoverLetterOptimization> listByWorkspace(UUID tenantId, UUID workspaceId);

    Page<CoverLetterOptimization> pageByWorkspace(UUID tenantId, UUID workspaceId, Pageable pageable);
}
