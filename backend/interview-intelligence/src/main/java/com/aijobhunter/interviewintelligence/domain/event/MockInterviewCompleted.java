package com.aijobhunter.interviewintelligence.domain.event;

import com.aijobhunter.common.ddd.AbstractDomainEvent;
import java.util.UUID;

public final class MockInterviewCompleted extends AbstractDomainEvent {

    private final UUID sessionId;
    private final UUID workspaceId;
    private final UUID tenantId;
    private final double overallScore;

    public MockInterviewCompleted(UUID sessionId, UUID workspaceId, UUID tenantId, double overallScore) {
        this.sessionId = sessionId;
        this.workspaceId = workspaceId;
        this.tenantId = tenantId;
        this.overallScore = overallScore;
    }

    public UUID sessionId() {
        return sessionId;
    }

    public UUID workspaceId() {
        return workspaceId;
    }

    public UUID tenantId() {
        return tenantId;
    }

    public double overallScore() {
        return overallScore;
    }
}
