package com.aijobhunter.coverletterintelligence.domain.event;

import com.aijobhunter.common.ddd.AbstractDomainEvent;
import java.util.UUID;

public final class CoverLetterUpdated extends AbstractDomainEvent {

    private final UUID workspaceId;
    private final UUID tenantId;

    public CoverLetterUpdated(UUID workspaceId, UUID tenantId) {
        this.workspaceId = workspaceId;
        this.tenantId = tenantId;
    }

    public UUID workspaceId() {
        return workspaceId;
    }

    public UUID tenantId() {
        return tenantId;
    }
}
