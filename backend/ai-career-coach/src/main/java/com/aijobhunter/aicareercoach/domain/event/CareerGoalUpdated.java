package com.aijobhunter.aicareercoach.domain.event;

import com.aijobhunter.common.ddd.AbstractDomainEvent;
import java.util.UUID;

public final class CareerGoalUpdated extends AbstractDomainEvent {

    private final UUID workspaceId;
    private final UUID goalId;
    private final UUID tenantId;

    public CareerGoalUpdated(UUID workspaceId, UUID goalId, UUID tenantId) {
        this.workspaceId = workspaceId;
        this.goalId = goalId;
        this.tenantId = tenantId;
    }

    public UUID workspaceId() {
        return workspaceId;
    }

    public UUID goalId() {
        return goalId;
    }

    public UUID tenantId() {
        return tenantId;
    }
}
