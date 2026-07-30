package com.aijobhunter.ai.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "ai_usage_events")
public class AiUsageEvent {

    @Id
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(nullable = false, length = 64)
    private String feature;

    @Column(nullable = false, length = 128)
    private String model;

    @Column(nullable = false, length = 64)
    private String provider;

    @Column(name = "prompt_tokens", nullable = false)
    private int promptTokens;

    @Column(name = "completion_tokens", nullable = false)
    private int completionTokens;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected AiUsageEvent() {
    }

    public AiUsageEvent(
            UUID id,
            UUID tenantId,
            String feature,
            String model,
            String provider,
            int promptTokens,
            int completionTokens) {
        this.id = id;
        this.tenantId = tenantId;
        this.feature = feature;
        this.model = model;
        this.provider = provider;
        this.promptTokens = promptTokens;
        this.completionTokens = completionTokens;
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getTenantId() {
        return tenantId;
    }

    public int totalTokens() {
        return promptTokens + completionTokens;
    }
}
