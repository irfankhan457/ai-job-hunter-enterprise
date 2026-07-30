package com.aijobhunter.applications.domain.event;

import com.aijobhunter.applications.domain.ApplicationStage;
import com.aijobhunter.common.ddd.AbstractDomainEvent;
import java.util.UUID;

public final class ApplicationStageChangedEvent extends AbstractDomainEvent {

    private final UUID tenantId;
    private final UUID applicationId;
    private final UUID userId;
    private final UUID jobId;
    private final ApplicationStage fromStage;
    private final ApplicationStage toStage;
    private final String jobTitle;
    private final String note;

    public ApplicationStageChangedEvent(
            UUID tenantId,
            UUID applicationId,
            UUID userId,
            UUID jobId,
            ApplicationStage fromStage,
            ApplicationStage toStage,
            String jobTitle,
            String note) {
        this.tenantId = tenantId;
        this.applicationId = applicationId;
        this.userId = userId;
        this.jobId = jobId;
        this.fromStage = fromStage;
        this.toStage = toStage;
        this.jobTitle = jobTitle;
        this.note = note;
    }

    public UUID tenantId() {
        return tenantId;
    }

    public UUID applicationId() {
        return applicationId;
    }

    public UUID userId() {
        return userId;
    }

    public UUID jobId() {
        return jobId;
    }

    public ApplicationStage fromStage() {
        return fromStage;
    }

    public ApplicationStage toStage() {
        return toStage;
    }

    public String jobTitle() {
        return jobTitle;
    }

    public String note() {
        return note;
    }
}
