package com.aijobhunter.interviewintelligence.domain.model;

import com.aijobhunter.common.ddd.AggregateRoot;
import com.aijobhunter.interviewintelligence.domain.event.MockInterviewCompleted;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/**
 * Mock interview session aggregate — question set frozen externally as {@link MockQuestionItem} rows.
 */
@Entity(name = "IiMockInterviewSession")
@Table(name = "ii_mock_sessions")
public class MockInterviewSession extends AggregateRoot {

    @Id
    private UUID id;

    @Column(name = "workspace_id", nullable = false)
    private UUID workspaceId;

    @Column(name = "owner_user_id", nullable = false)
    private UUID ownerUserId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private MockMode mode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private MockSessionStatus status;

    @Column(name = "overall_score")
    private Double overallScore;

    @Column(name = "config_json", columnDefinition = "text")
    private String configJson;

    @Column(name = "summary_json", columnDefinition = "text")
    private String summaryJson;

    @Column(name = "current_ordinal", nullable = false)
    private int currentOrdinal;

    @Column(name = "question_count", nullable = false)
    private int questionCount;

    @Column(name = "answered_count", nullable = false)
    private int answeredCount;

    @Column(name = "total_time_sec")
    private Integer totalTimeSec;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "paused_at")
    private Instant pausedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    protected MockInterviewSession() {
    }

    public MockInterviewSession(
            UUID id,
            UUID tenantId,
            UUID workspaceId,
            UUID ownerUserId,
            MockMode mode,
            String configJson) {
        if (tenantId == null || workspaceId == null || ownerUserId == null || mode == null) {
            throw new IllegalArgumentException("tenantId, workspaceId, ownerUserId and mode are required");
        }
        this.id = id == null ? UUID.randomUUID() : id;
        setTenantId(tenantId);
        this.workspaceId = workspaceId;
        this.ownerUserId = ownerUserId;
        this.mode = mode;
        this.status = MockSessionStatus.CREATED;
        this.configJson = configJson;
        this.currentOrdinal = 0;
        this.questionCount = 0;
        this.answeredCount = 0;
    }

    public void markReady(int questionCount) {
        if (status != MockSessionStatus.CREATED && status != MockSessionStatus.READY) {
            throw new IllegalStateException("Only CREATED sessions can become READY");
        }
        if (questionCount < 1) {
            throw new IllegalArgumentException("questionCount must be >= 1");
        }
        this.questionCount = questionCount;
        this.status = MockSessionStatus.READY;
        this.currentOrdinal = 0;
        this.answeredCount = 0;
    }

    public void start() {
        if (status != MockSessionStatus.READY && status != MockSessionStatus.CREATED) {
            throw new IllegalStateException("Only READY (or CREATED) sessions can be started; was " + status);
        }
        this.status = MockSessionStatus.IN_PROGRESS;
        this.startedAt = Instant.now();
        this.pausedAt = null;
    }

    public void pause() {
        if (status != MockSessionStatus.IN_PROGRESS) {
            throw new IllegalStateException("Only IN_PROGRESS sessions can be paused");
        }
        this.status = MockSessionStatus.PAUSED;
        this.pausedAt = Instant.now();
    }

    public void resume() {
        if (status != MockSessionStatus.PAUSED) {
            throw new IllegalStateException("Only PAUSED sessions can be resumed");
        }
        this.status = MockSessionStatus.IN_PROGRESS;
        this.pausedAt = null;
    }

    public void advanceAfterAnswer(Integer durationSec) {
        if (status != MockSessionStatus.IN_PROGRESS && status != MockSessionStatus.PAUSED) {
            throw new IllegalStateException("Cannot record answer in status " + status);
        }
        if (status == MockSessionStatus.PAUSED) {
            this.status = MockSessionStatus.IN_PROGRESS;
            this.pausedAt = null;
        }
        this.answeredCount = Math.min(this.questionCount, this.answeredCount + 1);
        this.currentOrdinal = Math.min(this.questionCount, this.currentOrdinal + 1);
        if (durationSec != null && durationSec > 0) {
            int prev = this.totalTimeSec == null ? 0 : this.totalTimeSec;
            this.totalTimeSec = prev + durationSec;
        }
    }

    public void complete(double overallScore, String summaryJson) {
        if (status != MockSessionStatus.IN_PROGRESS
                && status != MockSessionStatus.PAUSED
                && status != MockSessionStatus.READY
                && status != MockSessionStatus.CREATED) {
            throw new IllegalStateException("Session cannot be completed from status " + status);
        }
        if (overallScore < 0 || overallScore > 100) {
            throw new IllegalArgumentException("overallScore must be 0..100");
        }
        if (startedAt == null) {
            this.startedAt = Instant.now();
        }
        this.status = MockSessionStatus.COMPLETED;
        this.overallScore = overallScore;
        this.summaryJson = summaryJson;
        this.completedAt = Instant.now();
        this.pausedAt = null;
        if (this.totalTimeSec == null && this.startedAt != null) {
            long sec = Math.max(0, java.time.Duration.between(this.startedAt, this.completedAt).getSeconds());
            this.totalTimeSec = (int) Math.min(Integer.MAX_VALUE, sec);
        }
        registerEvent(new MockInterviewCompleted(id, workspaceId, getTenantId(), overallScore));
    }

    /** Convenience for legacy callers. */
    public void complete(double overallScore) {
        complete(overallScore, null);
    }

    public void cancel() {
        if (status.isTerminal()) {
            throw new IllegalStateException("Terminal session cannot be cancelled");
        }
        this.status = MockSessionStatus.CANCELLED;
        this.completedAt = Instant.now();
        this.pausedAt = null;
    }

    /** @deprecated use {@link #cancel()} */
    @Deprecated
    public void abandon() {
        cancel();
    }

    public void expire() {
        if (status.isTerminal()) {
            throw new IllegalStateException("Terminal session cannot expire");
        }
        this.status = MockSessionStatus.EXPIRED;
        this.completedAt = Instant.now();
        this.pausedAt = null;
    }

    public void setSummaryJson(String summaryJson) {
        this.summaryJson = summaryJson;
    }

    public boolean isOpen() {
        return status.isOpen();
    }

    public boolean isComplete() {
        return questionCount > 0 && answeredCount >= questionCount;
    }

    public double completionPercent() {
        if (questionCount <= 0) {
            return 0;
        }
        return Math.min(100.0, 100.0 * answeredCount / questionCount);
    }

    public UUID getId() {
        return id;
    }

    public UUID getWorkspaceId() {
        return workspaceId;
    }

    public UUID getOwnerUserId() {
        return ownerUserId;
    }

    public MockMode getMode() {
        return mode;
    }

    public MockSessionStatus getStatus() {
        return status;
    }

    public Double getOverallScore() {
        return overallScore;
    }

    public String getConfigJson() {
        return configJson;
    }

    public String getSummaryJson() {
        return summaryJson;
    }

    public int getCurrentOrdinal() {
        return currentOrdinal;
    }

    public int getQuestionCount() {
        return questionCount;
    }

    public int getAnsweredCount() {
        return answeredCount;
    }

    public Integer getTotalTimeSec() {
        return totalTimeSec;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public Instant getPausedAt() {
        return pausedAt;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }
}
