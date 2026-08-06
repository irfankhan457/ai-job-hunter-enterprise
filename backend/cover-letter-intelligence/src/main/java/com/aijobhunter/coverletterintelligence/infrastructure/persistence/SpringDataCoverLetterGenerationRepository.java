package com.aijobhunter.coverletterintelligence.infrastructure.persistence;

import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterGeneration;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataCoverLetterGenerationRepository extends JpaRepository<CoverLetterGeneration, UUID> {

    Optional<CoverLetterGeneration> findByIdAndTenantIdAndDeletedAtIsNull(UUID id, UUID tenantId);

    List<CoverLetterGeneration> findByTenantIdAndWorkspaceIdAndDeletedAtIsNullOrderByCreatedAtDesc(
            UUID tenantId, UUID workspaceId);
}
