package com.aijobhunter.interviewintelligence.domain.model;

import com.aijobhunter.common.domain.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity(name = "IiLearningPlanItem")
@Table(name = "ii_learning_items")
public class LearningPlanItem extends TenantScopedEntity {

    @Id
    private UUID id;

    @Column(name = "workspace_id", nullable = false)
    private UUID workspaceId;

    @Column(nullable = false, length = 200)
    private String topic;

    @Column(nullable = false)
    private int priority;

    @Column(name = "est_minutes", nullable = false)
    private int estMinutes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private LearningItemStatus status;

    @Column(name = "related_question_ids_json", columnDefinition = "text")
    private String relatedQuestionIdsJson;

    @Column(columnDefinition = "text")
    private String recommendation;

    @Column(columnDefinition = "text")
    private String rationale;

    @Column(name = "source_gap_json", columnDefinition = "text")
    private String sourceGapJson;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "plan_version", nullable = false)
    private int planVersion;

    protected LearningPlanItem() {
    }

    public LearningPlanItem(
            UUID id,
            UUID tenantId,
            UUID workspaceId,
            String topic,
            int priority,
            int estMinutes) {
        if (workspaceId == null || topic == null || topic.isBlank()) {
            throw new IllegalArgumentException("workspaceId and topic are required");
        }
        this.id = id == null ? UUID.randomUUID() : id;
        setTenantId(tenantId);
        this.workspaceId = workspaceId;
        this.topic = topic.trim();
        this.priority = priority;
        this.estMinutes = Math.max(1, estMinutes);
        this.status = LearningItemStatus.TODO;
        this.planVersion = 1;
    }

    public void markDone() {
        this.status = LearningItemStatus.DONE;
        this.completedAt = Instant.now();
    }

    public void markSkipped() {
        this.status = LearningItemStatus.SKIPPED;
        this.completedAt = Instant.now();
    }

    public void reopen() {
        this.status = LearningItemStatus.TODO;
        this.completedAt = null;
    }

    public void setRelatedQuestionIdsJson(String relatedQuestionIdsJson) {
        this.relatedQuestionIdsJson = relatedQuestionIdsJson;
    }

    public void setRecommendation(String recommendation) {
        this.recommendation = recommendation;
    }

    public void setRationale(String rationale) {
        this.rationale = rationale;
    }

    public void setSourceGapJson(String sourceGapJson) {
        this.sourceGapJson = sourceGapJson;
    }

    public void setPlanVersion(int planVersion) {
        this.planVersion = Math.max(1, planVersion);
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }

    public void setEstMinutes(int estMinutes) {
        this.estMinutes = Math.max(1, estMinutes);
    }

    public UUID getId() {
        return id;
    }

    public UUID getWorkspaceId() {
        return workspaceId;
    }

    public String getTopic() {
        return topic;
    }

    public int getPriority() {
        return priority;
    }

    public int getEstMinutes() {
        return estMinutes;
    }

    public LearningItemStatus getStatus() {
        return status;
    }

    public String getRelatedQuestionIdsJson() {
        return relatedQuestionIdsJson;
    }

    public String getRecommendation() {
        return recommendation;
    }

    public String getRationale() {
        return rationale;
    }

    public String getSourceGapJson() {
        return sourceGapJson;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    public int getPlanVersion() {
        return planVersion;
    }
}
