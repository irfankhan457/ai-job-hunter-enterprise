package com.aijobhunter.coverletterintelligence.domain.model;

import com.aijobhunter.common.domain.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity(name = "ClCoverLetterReview")
@Table(name = "cl_reviews")
public class CoverLetterReview extends TenantScopedEntity {

    @Id
    private UUID id;

    @Column(name = "workspace_id", nullable = false)
    private UUID workspaceId;

    @Column(name = "version_id", nullable = false)
    private UUID versionId;

    @Column(name = "reviewer_user_id")
    private UUID reviewerUserId;

    @Enumerated(EnumType.STRING)
    @Column(name = "review_type", nullable = false, length = 32)
    private ReviewType reviewType;

    @Enumerated(EnumType.STRING)
    @Column(length = 32)
    private ReviewDecision decision;

    @Column
    private Integer rating;

    @Column(columnDefinition = "text")
    private String comment;

    @Column(name = "findings_json", columnDefinition = "text")
    private String findingsJson;

    @Column(name = "scores_json", columnDefinition = "text")
    private String scoresJson;

    @Column(name = "prompt_name", length = 120)
    private String promptName;

    @Column(name = "prompt_version", length = 32)
    private String promptVersion;

    @Column(name = "provider_id", length = 64)
    private String providerId;

    @Column(name = "request_id", length = 64)
    private String requestId;

    @Column(name = "tokens_used")
    private Integer tokensUsed;

    @Column
    private Double confidence;

    protected CoverLetterReview() {
    }

    public CoverLetterReview(
            UUID id,
            UUID tenantId,
            UUID workspaceId,
            UUID versionId,
            UUID reviewerUserId,
            ReviewType reviewType) {
        if (tenantId == null || workspaceId == null || versionId == null || reviewType == null) {
            throw new IllegalArgumentException("tenantId, workspaceId, versionId and reviewType are required");
        }
        this.id = id == null ? UUID.randomUUID() : id;
        setTenantId(tenantId);
        this.workspaceId = workspaceId;
        this.versionId = versionId;
        this.reviewerUserId = reviewerUserId;
        this.reviewType = reviewType;
        this.decision = ReviewDecision.COMMENT;
    }

    public void applyDecision(ReviewDecision decision, Integer rating, String comment) {
        if (decision != null) {
            this.decision = decision;
        }
        if (rating != null) {
            if (rating < 1 || rating > 5) {
                throw new IllegalArgumentException("rating must be between 1 and 5");
            }
            this.rating = rating;
        }
        if (comment != null) {
            this.comment = comment;
        }
    }

    public void applyPayloads(String findingsJson, String scoresJson) {
        this.findingsJson = findingsJson;
        this.scoresJson = scoresJson;
    }

    public void applyAiMetadata(
            String promptName,
            String promptVersion,
            String providerId,
            String requestId,
            Integer tokensUsed,
            Double confidence) {
        this.promptName = promptName;
        this.promptVersion = promptVersion;
        this.providerId = providerId;
        this.requestId = requestId;
        this.tokensUsed = tokensUsed;
        this.confidence = confidence;
    }

    public UUID getId() {
        return id;
    }

    public UUID getWorkspaceId() {
        return workspaceId;
    }

    public UUID getVersionId() {
        return versionId;
    }

    public UUID getReviewerUserId() {
        return reviewerUserId;
    }

    public ReviewType getReviewType() {
        return reviewType;
    }

    public ReviewDecision getDecision() {
        return decision;
    }

    public Integer getRating() {
        return rating;
    }

    public String getComment() {
        return comment;
    }

    public String getFindingsJson() {
        return findingsJson;
    }

    public String getScoresJson() {
        return scoresJson;
    }

    public String getPromptName() {
        return promptName;
    }

    public String getPromptVersion() {
        return promptVersion;
    }

    public String getProviderId() {
        return providerId;
    }

    public String getRequestId() {
        return requestId;
    }

    public Integer getTokensUsed() {
        return tokensUsed;
    }

    public Double getConfidence() {
        return confidence;
    }
}
