package com.aijobhunter.aiplatform.domain;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public final class AIRequest {

    private final String requestId;
    private final String model;
    private final String systemPrompt;
    private final String userPrompt;
    private final List<ChatMessage> messages;
    private final Double temperature;
    private final Integer maxTokens;
    private final Map<String, Object> metadata;
    private final boolean stream;

    private AIRequest(Builder b) {
        this.requestId = b.requestId == null ? UUID.randomUUID().toString() : b.requestId;
        this.model = b.model;
        this.systemPrompt = b.systemPrompt;
        this.userPrompt = b.userPrompt;
        this.messages = b.messages == null ? List.of() : List.copyOf(b.messages);
        this.temperature = b.temperature;
        this.maxTokens = b.maxTokens;
        this.metadata = b.metadata == null ? Map.of() : Collections.unmodifiableMap(Map.copyOf(b.metadata));
        this.stream = b.stream;
    }

    public static Builder builder() {
        return new Builder();
    }

    public String requestId() {
        return requestId;
    }

    public Optional<String> model() {
        return Optional.ofNullable(model);
    }

    public Optional<String> systemPrompt() {
        return Optional.ofNullable(systemPrompt);
    }

    public Optional<String> userPrompt() {
        return Optional.ofNullable(userPrompt);
    }

    public List<ChatMessage> messages() {
        return messages;
    }

    public Optional<Double> temperature() {
        return Optional.ofNullable(temperature);
    }

    public Optional<Integer> maxTokens() {
        return Optional.ofNullable(maxTokens);
    }

    public Map<String, Object> metadata() {
        return metadata;
    }

    public boolean stream() {
        return stream;
    }

    public record ChatMessage(String role, String content) {
        public ChatMessage {
            Objects.requireNonNull(role, "role");
            Objects.requireNonNull(content, "content");
        }
    }

    public static final class Builder {
        private String requestId;
        private String model;
        private String systemPrompt;
        private String userPrompt;
        private List<ChatMessage> messages;
        private Double temperature;
        private Integer maxTokens;
        private Map<String, Object> metadata;
        private boolean stream;

        public Builder requestId(String requestId) {
            this.requestId = requestId;
            return this;
        }

        public Builder model(String model) {
            this.model = model;
            return this;
        }

        public Builder systemPrompt(String systemPrompt) {
            this.systemPrompt = systemPrompt;
            return this;
        }

        public Builder userPrompt(String userPrompt) {
            this.userPrompt = userPrompt;
            return this;
        }

        public Builder messages(List<ChatMessage> messages) {
            this.messages = messages;
            return this;
        }

        public Builder temperature(Double temperature) {
            this.temperature = temperature;
            return this;
        }

        public Builder maxTokens(Integer maxTokens) {
            this.maxTokens = maxTokens;
            return this;
        }

        public Builder metadata(Map<String, Object> metadata) {
            this.metadata = metadata;
            return this;
        }

        public Builder stream(boolean stream) {
            this.stream = stream;
            return this;
        }

        public AIRequest build() {
            return new AIRequest(this);
        }
    }
}
