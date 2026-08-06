package com.aijobhunter.coverletterintelligence.infrastructure.persistence;

import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterFeedback;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataCoverLetterFeedbackRepository extends JpaRepository<CoverLetterFeedback, UUID> {

    List<CoverLetterFeedback> findByTenantIdAndWorkspaceIdAndDeletedAtIsNullOrderByCreatedAtDesc(
            UUID tenantId, UUID workspaceId);
}
