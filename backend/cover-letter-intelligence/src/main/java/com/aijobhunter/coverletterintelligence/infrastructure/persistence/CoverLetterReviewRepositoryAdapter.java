package com.aijobhunter.coverletterintelligence.infrastructure.persistence;

import com.aijobhunter.coverletterintelligence.application.port.CoverLetterReviewRepositoryPort;
import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterAtsEvaluation;
import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterReview;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

@Component
public class CoverLetterReviewRepositoryAdapter implements CoverLetterReviewRepositoryPort {

    private final SpringDataCoverLetterReviewRepository reviewRepository;
    private final SpringDataCoverLetterAtsEvaluationRepository atsRepository;

    public CoverLetterReviewRepositoryAdapter(
            SpringDataCoverLetterReviewRepository reviewRepository,
            SpringDataCoverLetterAtsEvaluationRepository atsRepository) {
        this.reviewRepository = reviewRepository;
        this.atsRepository = atsRepository;
    }

    @Override
    public CoverLetterReview saveReview(CoverLetterReview review) {
        return reviewRepository.save(review);
    }

    @Override
    public List<CoverLetterReview> listReviewsByWorkspace(UUID tenantId, UUID workspaceId) {
        return reviewRepository.findByTenantIdAndWorkspaceIdAndDeletedAtIsNullOrderByCreatedAtDesc(
                tenantId, workspaceId);
    }

    @Override
    public Page<CoverLetterReview> pageReviewsByWorkspace(UUID tenantId, UUID workspaceId, Pageable pageable) {
        return reviewRepository.findByTenantIdAndWorkspaceIdAndDeletedAtIsNull(tenantId, workspaceId, pageable);
    }

    @Override
    public CoverLetterAtsEvaluation saveAtsEvaluation(CoverLetterAtsEvaluation evaluation) {
        return atsRepository.save(evaluation);
    }

    @Override
    public Optional<CoverLetterAtsEvaluation> findLatestAtsByWorkspace(UUID tenantId, UUID workspaceId) {
        return atsRepository.findFirstByTenantIdAndWorkspaceIdAndDeletedAtIsNullOrderByCreatedAtDesc(
                tenantId, workspaceId);
    }

    @Override
    public List<CoverLetterAtsEvaluation> listAtsByWorkspace(UUID tenantId, UUID workspaceId) {
        return atsRepository.findByTenantIdAndWorkspaceIdAndDeletedAtIsNullOrderByCreatedAtDesc(
                tenantId, workspaceId);
    }

    @Override
    public Page<CoverLetterAtsEvaluation> pageAtsByWorkspace(UUID tenantId, UUID workspaceId, Pageable pageable) {
        return atsRepository.findByTenantIdAndWorkspaceIdAndDeletedAtIsNull(tenantId, workspaceId, pageable);
    }
}
