package com.aijobhunter.interviewintelligence.domain.event;

import com.aijobhunter.common.ddd.AbstractDomainEvent;
import java.util.UUID;

public final class WeaknessMapUpdated extends AbstractDomainEvent {

    private final UUID workspaceId;
    private final UUID tenantId;
    private final int weaknessCount;

    public WeaknessMapUpdated(UUID workspaceId, UUID tenantId, int weaknessCount) {
        this.workspaceId = workspaceId;
        this.tenantId = tenantId;
        this.weaknessCount = weaknessCount;
    }

    public UUID workspaceId() {
        return workspaceId;
    }

    public UUID tenantId() {
        return tenantId;
    }

    public int weaknessCount() {
        return weaknessCount;
    }
}
