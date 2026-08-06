package com.aijobhunter.coverletterintelligence.domain.event;

import com.aijobhunter.common.ddd.AbstractDomainEvent;
import java.util.UUID;

public final class CoverLetterCreated extends AbstractDomainEvent {

    private final UUID workspaceId;
    private final UUID tenantId;
    private final UUID ownerUserId;

    public CoverLetterCreated(UUID workspaceId, UUID tenantId, UUID ownerUserId) {
        this.workspaceId = workspaceId;
        this.tenantId = tenantId;
        this.ownerUserId = ownerUserId;
    }

    public UUID workspaceId() {
        return workspaceId;
    }

    public UUID tenantId() {
        return tenantId;
    }

    public UUID ownerUserId() {
        return ownerUserId;
    }
}
