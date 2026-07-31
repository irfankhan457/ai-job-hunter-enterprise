package com.aijobhunter.interviewintelligence.domain.event;

import com.aijobhunter.common.ddd.AbstractDomainEvent;
import java.util.UUID;

public final class InterviewAiDegraded extends AbstractDomainEvent {

    private final UUID workspaceId;
    private final UUID tenantId;
    private final String reason;

    public InterviewAiDegraded(UUID workspaceId, UUID tenantId, String reason) {
        this.workspaceId = workspaceId;
        this.tenantId = tenantId;
        this.reason = reason == null ? "" : reason;
    }

    public UUID workspaceId() {
        return workspaceId;
    }

    public UUID tenantId() {
        return tenantId;
    }

    public String reason() {
        return reason;
    }
}
