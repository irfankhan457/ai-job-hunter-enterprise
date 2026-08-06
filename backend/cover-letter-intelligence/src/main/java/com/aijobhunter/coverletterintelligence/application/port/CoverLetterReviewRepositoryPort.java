package com.aijobhunter.coverletterintelligence.application.port;

import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterAtsEvaluation;
import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterReview;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CoverLetterReviewRepositoryPort {

    CoverLetterReview saveReview(CoverLetterReview review);

    List<CoverLetterReview> listReviewsByWorkspace(UUID tenantId, UUID workspaceId);

    Page<CoverLetterReview> pageReviewsByWorkspace(UUID tenantId, UUID workspaceId, Pageable pageable);

    CoverLetterAtsEvaluation saveAtsEvaluation(CoverLetterAtsEvaluation evaluation);

    Optional<CoverLetterAtsEvaluation> findLatestAtsByWorkspace(UUID tenantId, UUID workspaceId);

    List<CoverLetterAtsEvaluation> listAtsByWorkspace(UUID tenantId, UUID workspaceId);

    Page<CoverLetterAtsEvaluation> pageAtsByWorkspace(UUID tenantId, UUID workspaceId, Pageable pageable);
}
