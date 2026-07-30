package com.aijobhunter.applicationmanagement.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "am_analytics_events")
public class AnalyticsEvent {

    @Id
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "application_id")
    private UUID applicationId;

    @Column(name = "event_name", nullable = false, length = 120)
    private String eventName;

    @Column(name = "payload_json", columnDefinition = "text")
    private String payloadJson;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected AnalyticsEvent() {
    }

    public AnalyticsEvent(UUID id, UUID tenantId, UUID applicationId, String eventName, String payloadJson) {
        this.id = id == null ? UUID.randomUUID() : id;
        this.tenantId = tenantId;
        this.applicationId = applicationId;
        this.eventName = eventName;
        this.payloadJson = payloadJson;
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public String getEventName() {
        return eventName;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
