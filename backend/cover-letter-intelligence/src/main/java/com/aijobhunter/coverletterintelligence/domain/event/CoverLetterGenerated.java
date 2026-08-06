package com.aijobhunter.coverletterintelligence.domain.event;

import com.aijobhunter.common.ddd.AbstractDomainEvent;
import java.util.UUID;

public final class CoverLetterGenerated extends AbstractDomainEvent {

    private final UUID workspaceId;
    private final UUID versionId;
    private final UUID tenantId;
    private final int versionNumber;

    public CoverLetterGenerated(UUID workspaceId, UUID versionId, UUID tenantId, int versionNumber) {
        this.workspaceId = workspaceId;
        this.versionId = versionId;
        this.tenantId = tenantId;
        this.versionNumber = versionNumber;
    }

    public UUID workspaceId() {
        return workspaceId;
    }

    public UUID versionId() {
        return versionId;
    }

    public UUID tenantId() {
        return tenantId;
    }

    public int versionNumber() {
        return versionNumber;
    }
}
