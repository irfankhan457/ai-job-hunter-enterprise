package com.aijobhunter.applications.domain.event;

import com.aijobhunter.common.ddd.AbstractDomainEvent;
import java.util.UUID;

public final class ApplicationCreatedEvent extends AbstractDomainEvent {

    private final UUID tenantId;
    private final UUID applicationId;
    private final UUID userId;
    private final UUID jobId;
    private final String jobTitle;
    private final String company;

    public ApplicationCreatedEvent(
            UUID tenantId, UUID applicationId, UUID userId, UUID jobId, String jobTitle, String company) {
        this.tenantId = tenantId;
        this.applicationId = applicationId;
        this.userId = userId;
        this.jobId = jobId;
        this.jobTitle = jobTitle;
        this.company = company;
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

    public String jobTitle() {
        return jobTitle;
    }

    public String company() {
        return company;
    }
}
