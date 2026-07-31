package com.aijobhunter.interviewintelligence.domain.event;

import com.aijobhunter.common.ddd.AbstractDomainEvent;
import java.util.UUID;

public final class InterviewPrepCreated extends AbstractDomainEvent {

    private final UUID workspaceId;
    private final UUID tenantId;
    private final UUID profileId;
    private final UUID jobId;

    public InterviewPrepCreated(UUID workspaceId, UUID tenantId, UUID profileId, UUID jobId) {
        this.workspaceId = workspaceId;
        this.tenantId = tenantId;
        this.profileId = profileId;
        this.jobId = jobId;
    }

    public UUID workspaceId() {
        return workspaceId;
    }

    public UUID tenantId() {
        return tenantId;
    }

    public UUID profileId() {
        return profileId;
    }

    public UUID jobId() {
        return jobId;
    }
}
