package com.aijobhunter.aiplatform.domain;

import java.time.Instant;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class AIResponse {

    private final String requestId;
    private final AIProviderId providerId;
    private final String model;
    private final String content;
    private final AIUsage usage;
    private final Instant completedAt;
    private final Map<String, Object> metadata;

    public AIResponse(
            String requestId,
            AIProviderId providerId,
            String model,
            String content,
            AIUsage usage,
            Instant completedAt,
            Map<String, Object> metadata) {
        this.requestId = Objects.requireNonNull(requestId, "requestId");
        this.providerId = Objects.requireNonNull(providerId, "providerId");
        this.model = model;
        this.content = content == null ? "" : content;
        this.usage = usage == null ? AIUsage.empty() : usage;
        this.completedAt = completedAt == null ? Instant.now() : completedAt;
        this.metadata = metadata == null ? Map.of() : Collections.unmodifiableMap(Map.copyOf(metadata));
    }

    public static AIResponse of(
            String requestId, AIProviderId providerId, String model, String content, AIUsage usage) {
        return new AIResponse(requestId, providerId, model, content, usage, Instant.now(), Map.of());
    }

    public String requestId() {
        return requestId;
    }

    public AIProviderId providerId() {
        return providerId;
    }

    public Optional<String> model() {
        return Optional.ofNullable(model);
    }

    public String content() {
        return content;
    }

    public AIUsage usage() {
        return usage;
    }

    public Instant completedAt() {
        return completedAt;
    }

    public Map<String, Object> metadata() {
        return metadata;
    }
}
