package com.aijobhunter.interviewintelligence.domain.event;

import com.aijobhunter.common.ddd.AbstractDomainEvent;
import java.util.UUID;

public final class LearningPlanUpdated extends AbstractDomainEvent {

    private final UUID workspaceId;
    private final UUID tenantId;
    private final int itemCount;

    public LearningPlanUpdated(UUID workspaceId, UUID tenantId, int itemCount) {
        this.workspaceId = workspaceId;
        this.tenantId = tenantId;
        this.itemCount = itemCount;
    }

    public UUID workspaceId() {
        return workspaceId;
    }

    public UUID tenantId() {
        return tenantId;
    }

    public int itemCount() {
        return itemCount;
    }
}
