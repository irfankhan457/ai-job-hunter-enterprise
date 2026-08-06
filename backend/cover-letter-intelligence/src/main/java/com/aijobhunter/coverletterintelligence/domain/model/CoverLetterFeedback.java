package com.aijobhunter.coverletterintelligence.domain.model;

import com.aijobhunter.common.domain.TenantScopedEntity;
import com.aijobhunter.common.error.ApiException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity(name = "ClCoverLetterFeedback")
@Table(name = "cl_feedback")
public class CoverLetterFeedback extends TenantScopedEntity {

    @Id
    private UUID id;

    @Column(name = "workspace_id", nullable = false)
    private UUID workspaceId;

    @Column(name = "version_id", nullable = false)
    private UUID versionId;

    @Column(name = "owner_user_id", nullable = false)
    private UUID ownerUserId;

    @Column(nullable = false)
    private int rating;

    @Column(columnDefinition = "text")
    private String comment;

    @Column(name = "helpful")
    private Boolean helpful;

    protected CoverLetterFeedback() {
    }

    public CoverLetterFeedback(
            UUID id, UUID tenantId, UUID workspaceId, UUID versionId, UUID ownerUserId, int rating) {
        if (tenantId == null || workspaceId == null || versionId == null || ownerUserId == null) {
            throw new IllegalArgumentException("tenantId, workspaceId, versionId and ownerUserId are required");
        }
        if (rating < 1 || rating > 5) {
            throw ApiException.badRequest("rating must be between 1 and 5");
        }
        this.id = id == null ? UUID.randomUUID() : id;
        setTenantId(tenantId);
        this.workspaceId = workspaceId;
        this.versionId = versionId;
        this.ownerUserId = ownerUserId;
        this.rating = rating;
    }

    public void update(int rating, String comment, Boolean helpful) {
        if (rating < 1 || rating > 5) {
            throw ApiException.badRequest("rating must be between 1 and 5");
        }
        this.rating = rating;
        if (comment != null) {
            this.comment = comment;
        }
        if (helpful != null) {
            this.helpful = helpful;
        }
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

    public UUID getOwnerUserId() {
        return ownerUserId;
    }

    public int getRating() {
        return rating;
    }

    public String getComment() {
        return comment;
    }

    public Boolean getHelpful() {
        return helpful;
    }
}
