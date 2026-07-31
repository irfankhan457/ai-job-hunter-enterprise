package com.aijobhunter.interviewintelligence.domain.model;

import com.aijobhunter.common.domain.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity(name = "IiMockQuestionItem")
@Table(name = "ii_mock_items")
public class MockQuestionItem extends TenantScopedEntity {

    @Id
    private UUID id;

    @Column(name = "session_id", nullable = false)
    private UUID sessionId;

    @Column(name = "question_id")
    private UUID questionId;

    @Column(nullable = false)
    private int ordinal;

    @Column(name = "question_snapshot", nullable = false, columnDefinition = "text")
    private String questionSnapshot;

    @Column(name = "time_limit_sec")
    private Integer timeLimitSec;

    protected MockQuestionItem() {
    }

    public MockQuestionItem(
            UUID id,
            UUID tenantId,
            UUID sessionId,
            UUID questionId,
            int ordinal,
            String questionSnapshot,
            Integer timeLimitSec) {
        if (sessionId == null || questionSnapshot == null || questionSnapshot.isBlank()) {
            throw new IllegalArgumentException("sessionId and questionSnapshot are required");
        }
        this.id = id == null ? UUID.randomUUID() : id;
        setTenantId(tenantId);
        this.sessionId = sessionId;
        this.questionId = questionId;
        this.ordinal = ordinal;
        this.questionSnapshot = questionSnapshot.trim();
        this.timeLimitSec = timeLimitSec;
    }

    public UUID getId() {
        return id;
    }

    public UUID getSessionId() {
        return sessionId;
    }

    public UUID getQuestionId() {
        return questionId;
    }

    public int getOrdinal() {
        return ordinal;
    }

    public String getQuestionSnapshot() {
        return questionSnapshot;
    }

    public Integer getTimeLimitSec() {
        return timeLimitSec;
    }
}
