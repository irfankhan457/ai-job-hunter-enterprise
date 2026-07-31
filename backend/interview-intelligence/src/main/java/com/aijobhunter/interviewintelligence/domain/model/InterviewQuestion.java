package com.aijobhunter.interviewintelligence.domain.model;

import com.aijobhunter.common.domain.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity(name = "IiInterviewQuestion")
@Table(name = "ii_questions")
public class InterviewQuestion extends TenantScopedEntity {

    @Id
    private UUID id;

    @Column(name = "workspace_id", nullable = false)
    private UUID workspaceId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private QuestionCategory category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Difficulty difficulty;

    @Column(nullable = false, columnDefinition = "text")
    private String body;

    @Column(name = "tags_json", columnDefinition = "text")
    private String tagsJson;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private QuestionSource source;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private ConfidenceLevel confidence;

    @Column(name = "rank_order", nullable = false)
    private int rankOrder;

    @Column(name = "favorite_flag", nullable = false)
    private boolean favoriteFlag;

    @Column(name = "prepared_flag", nullable = false)
    private boolean preparedFlag;

    @Column(name = "hidden_flag", nullable = false)
    private boolean hiddenFlag;

    protected InterviewQuestion() {
    }

    public InterviewQuestion(
            UUID id,
            UUID tenantId,
            UUID workspaceId,
            QuestionCategory category,
            Difficulty difficulty,
            String body,
            QuestionSource source,
            ConfidenceLevel confidence,
            int rankOrder) {
        if (workspaceId == null || category == null || difficulty == null || body == null || body.isBlank()) {
            throw new IllegalArgumentException("workspaceId, category, difficulty and body are required");
        }
        this.id = id == null ? UUID.randomUUID() : id;
        setTenantId(tenantId);
        this.workspaceId = workspaceId;
        this.category = category;
        this.difficulty = difficulty;
        this.body = body.trim();
        this.source = source == null ? QuestionSource.DETERMINISTIC : source;
        this.confidence = confidence == null ? ConfidenceLevel.UNKNOWN : confidence;
        this.rankOrder = rankOrder;
        this.favoriteFlag = false;
        this.preparedFlag = false;
        this.hiddenFlag = false;
    }

    public void markFavorite(boolean favorite) {
        this.favoriteFlag = favorite;
    }

    public void markPrepared(boolean prepared) {
        this.preparedFlag = prepared;
    }

    public void markHidden(boolean hidden) {
        this.hiddenFlag = hidden;
    }

    public void setTagsJson(String tagsJson) {
        this.tagsJson = tagsJson;
    }

    public UUID getId() {
        return id;
    }

    public UUID getWorkspaceId() {
        return workspaceId;
    }

    public QuestionCategory getCategory() {
        return category;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public String getBody() {
        return body;
    }

    public String getTagsJson() {
        return tagsJson;
    }

    public QuestionSource getSource() {
        return source;
    }

    public ConfidenceLevel getConfidence() {
        return confidence;
    }

    public int getRankOrder() {
        return rankOrder;
    }

    public boolean isFavoriteFlag() {
        return favoriteFlag;
    }

    public boolean isPreparedFlag() {
        return preparedFlag;
    }

    public boolean isHiddenFlag() {
        return hiddenFlag;
    }
}
