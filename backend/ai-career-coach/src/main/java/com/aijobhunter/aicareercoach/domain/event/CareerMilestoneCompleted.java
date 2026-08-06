package com.aijobhunter.aicareercoach.domain.event;

import com.aijobhunter.common.ddd.AbstractDomainEvent;
import java.util.UUID;

public final class CareerMilestoneCompleted extends AbstractDomainEvent {

    private final UUID workspaceId;
    private final UUID milestoneId;
    private final UUID roadmapId;
    private final UUID tenantId;

    public CareerMilestoneCompleted(UUID workspaceId, UUID milestoneId, UUID roadmapId, UUID tenantId) {
        this.workspaceId = workspaceId;
        this.milestoneId = milestoneId;
        this.roadmapId = roadmapId;
        this.tenantId = tenantId;
    }

    public UUID workspaceId() {
        return workspaceId;
    }

    public UUID milestoneId() {
        return milestoneId;
    }

    public UUID roadmapId() {
        return roadmapId;
    }

    public UUID tenantId() {
        return tenantId;
    }
}
