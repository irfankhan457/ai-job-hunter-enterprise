package com.aijobhunter.aicareercoach.domain.event;

import com.aijobhunter.common.ddd.AbstractDomainEvent;
import java.util.UUID;

public final class CareerRecommendationGenerated extends AbstractDomainEvent {

    private final UUID workspaceId;
    private final UUID recommendationId;
    private final UUID tenantId;

    public CareerRecommendationGenerated(UUID workspaceId, UUID recommendationId, UUID tenantId) {
        this.workspaceId = workspaceId;
        this.recommendationId = recommendationId;
        this.tenantId = tenantId;
    }

    public UUID workspaceId() {
        return workspaceId;
    }

    public UUID recommendationId() {
        return recommendationId;
    }

    public UUID tenantId() {
        return tenantId;
    }
}
