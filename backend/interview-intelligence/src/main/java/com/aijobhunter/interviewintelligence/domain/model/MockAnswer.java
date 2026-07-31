package com.aijobhunter.interviewintelligence.domain.model;

import com.aijobhunter.common.domain.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity(name = "IiMockAnswer")
@Table(name = "ii_mock_answers")
public class MockAnswer extends TenantScopedEntity {

    @Id
    private UUID id;

    @Column(name = "session_id", nullable = false)
    private UUID sessionId;

    @Column(name = "mock_item_id", nullable = false, unique = true)
    private UUID mockItemId;

    @Column(name = "answer_text", nullable = false, columnDefinition = "text")
    private String answerText;

    @Column(name = "duration_sec")
    private Integer durationSec;

    @Column
    private Double score;

    @Column(name = "feedback_json", columnDefinition = "text")
    private String feedbackJson;

    @Column(name = "practice_answer_id")
    private UUID practiceAnswerId;

    @Column(length = 32)
    private String category;

    protected MockAnswer() {
    }

    public MockAnswer(
            UUID id,
            UUID tenantId,
            UUID sessionId,
            UUID mockItemId,
            String answerText,
            Integer durationSec) {
        if (sessionId == null || mockItemId == null || answerText == null || answerText.isBlank()) {
            throw new IllegalArgumentException("sessionId, mockItemId and answerText are required");
        }
        this.id = id == null ? UUID.randomUUID() : id;
        setTenantId(tenantId);
        this.sessionId = sessionId;
        this.mockItemId = mockItemId;
        this.answerText = answerText.trim();
        this.durationSec = durationSec;
    }

    public void applyScore(double score, String feedbackJson) {
        if (score < 0 || score > 100) {
            throw new IllegalArgumentException("score must be 0..100");
        }
        this.score = score;
        this.feedbackJson = feedbackJson;
    }

    public void setPracticeAnswerId(UUID practiceAnswerId) {
        this.practiceAnswerId = practiceAnswerId;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public UUID getId() {
        return id;
    }

    public UUID getSessionId() {
        return sessionId;
    }

    public UUID getMockItemId() {
        return mockItemId;
    }

    public String getAnswerText() {
        return answerText;
    }

    public Integer getDurationSec() {
        return durationSec;
    }

    public Double getScore() {
        return score;
    }

    public String getFeedbackJson() {
        return feedbackJson;
    }

    public UUID getPracticeAnswerId() {
        return practiceAnswerId;
    }

    public String getCategory() {
        return category;
    }
}
