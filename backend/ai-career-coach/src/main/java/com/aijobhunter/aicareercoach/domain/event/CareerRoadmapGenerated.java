package com.aijobhunter.aicareercoach.domain.event;

import com.aijobhunter.common.ddd.AbstractDomainEvent;
import java.util.UUID;

public final class CareerRoadmapGenerated extends AbstractDomainEvent {

    private final UUID workspaceId;
    private final UUID roadmapId;
    private final UUID tenantId;
    private final int versionNumber;

    public CareerRoadmapGenerated(UUID workspaceId, UUID roadmapId, UUID tenantId, int versionNumber) {
        this.workspaceId = workspaceId;
        this.roadmapId = roadmapId;
        this.tenantId = tenantId;
        this.versionNumber = versionNumber;
    }

    public UUID workspaceId() {
        return workspaceId;
    }

    public UUID roadmapId() {
        return roadmapId;
    }

    public UUID tenantId() {
        return tenantId;
    }

    public int versionNumber() {
        return versionNumber;
    }
}
