package com.aijobhunter.interviewintelligence.domain.event;

import com.aijobhunter.common.ddd.AbstractDomainEvent;
import com.aijobhunter.interviewintelligence.domain.model.AiStatus;
import java.util.UUID;

public final class InterviewPrepReady extends AbstractDomainEvent {

    private final UUID workspaceId;
    private final UUID tenantId;
    private final AiStatus aiStatus;

    public InterviewPrepReady(UUID workspaceId, UUID tenantId, AiStatus aiStatus) {
        this.workspaceId = workspaceId;
        this.tenantId = tenantId;
        this.aiStatus = aiStatus == null ? AiStatus.NONE : aiStatus;
    }

    public UUID workspaceId() {
        return workspaceId;
    }

    public UUID tenantId() {
        return tenantId;
    }

    public AiStatus aiStatus() {
        return aiStatus;
    }
}
