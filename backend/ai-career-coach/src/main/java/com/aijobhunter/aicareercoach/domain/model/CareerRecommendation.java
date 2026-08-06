package com.aijobhunter.aicareercoach.domain.model;

import com.aijobhunter.aicareercoach.domain.event.CareerRecommendationGenerated;
import com.aijobhunter.common.ddd.AggregateRoot;
import com.aijobhunter.common.error.ApiException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.util.UUID;

@Entity(name = "CcCareerRecommendation")
@Table(name = "cc_recommendations")
public class CareerRecommendation extends AggregateRoot {

    @Id
    private UUID id;

    @Column(name = "workspace_id", nullable = false)
    private UUID workspaceId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 64)
    private RecommendationCategory category;

    @Column(nullable = false, length = 300)
    private String title;

    @Column(columnDefinition = "text")
    private String body;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private GoalPriority priority;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private RecommendationStatus status;

    @Column(name = "deep_link", length = 500)
    private String deepLink;

    @Column(length = 64)
    private String source;

    @Column
    private Double confidence;

    @Column(name = "generated_at")
    private Instant generatedAt;

    @Column(name = "dismissed_at")
    private Instant dismissedAt;

    @Version
    @Column(name = "row_version", nullable = false)
    private long rowVersion;

    protected CareerRecommendation() {
    }

    public CareerRecommendation(
            UUID id,
            UUID tenantId,
            UUID workspaceId,
            RecommendationCategory category,
            String title) {
        if (tenantId == null || workspaceId == null) {
            throw new IllegalArgumentException("tenantId and workspaceId are required");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("title is required");
        }
        this.id = id == null ? UUID.randomUUID() : id;
        setTenantId(tenantId);
        this.workspaceId = workspaceId;
        this.category = category == null ? RecommendationCategory.OTHER : category;
        this.title = title.trim();
        this.priority = GoalPriority.MEDIUM;
        this.status = RecommendationStatus.OPEN;
        this.generatedAt = Instant.now();
        registerEvent(new CareerRecommendationGenerated(workspaceId, this.id, tenantId));
    }

    public void applyBody(String body, Double confidence, String source, String deepLink) {
        this.body = body;
        this.confidence = confidence;
        this.source = source;
        this.deepLink = deepLink;
    }

    public void accept() {
        if (status == RecommendationStatus.DISMISSED) {
            throw ApiException.badRequest("Cannot accept a dismissed recommendation");
        }
        this.status = RecommendationStatus.ACCEPTED;
    }

    public void markDone() {
        this.status = RecommendationStatus.DONE;
    }

    public void dismiss() {
        this.status = RecommendationStatus.DISMISSED;
        this.dismissedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getWorkspaceId() {
        return workspaceId;
    }

    public RecommendationCategory getCategory() {
        return category;
    }

    public String getTitle() {
        return title;
    }

    public String getBody() {
        return body;
    }

    public GoalPriority getPriority() {
        return priority;
    }

    public RecommendationStatus getStatus() {
        return status;
    }

    public String getDeepLink() {
        return deepLink;
    }

    public String getSource() {
        return source;
    }

    public Double getConfidence() {
        return confidence;
    }

    public Instant getGeneratedAt() {
        return generatedAt;
    }

    public Instant getDismissedAt() {
        return dismissedAt;
    }

    public long getRowVersion() {
        return rowVersion;
    }

    public void setPriority(GoalPriority priority) {
        if (priority != null) {
            this.priority = priority;
        }
    }
}
