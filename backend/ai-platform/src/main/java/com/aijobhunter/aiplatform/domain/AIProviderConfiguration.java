package com.aijobhunter.aiplatform.domain;

import java.time.Duration;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Runtime configuration for a provider. Secrets come from environment variables only —
 * never hard-coded in source.
 */
public final class AIProviderConfiguration {

    private final AIProviderId providerId;
    private final boolean enabled;
    private final String apiKeyEnvVar;
    private final String baseUrl;
    private final String defaultModel;
    private final Duration timeout;
    private final int maxRetries;
    private final Map<String, String> headers;
    private final Map<String, String> extra;

    private AIProviderConfiguration(Builder b) {
        this.providerId = Objects.requireNonNull(b.providerId, "providerId");
        this.enabled = b.enabled;
        this.apiKeyEnvVar = b.apiKeyEnvVar;
        this.baseUrl = b.baseUrl;
        this.defaultModel = b.defaultModel;
        this.timeout = b.timeout == null ? Duration.ofSeconds(30) : b.timeout;
        this.maxRetries = Math.max(0, b.maxRetries);
        this.headers = b.headers == null ? Map.of() : Collections.unmodifiableMap(Map.copyOf(b.headers));
        this.extra = b.extra == null ? Map.of() : Collections.unmodifiableMap(Map.copyOf(b.extra));
    }

    public static Builder builder(AIProviderId providerId) {
        return new Builder(providerId);
    }

    public AIProviderId providerId() {
        return providerId;
    }

    public boolean enabled() {
        return enabled;
    }

    public Optional<String> apiKeyEnvVar() {
        return Optional.ofNullable(apiKeyEnvVar);
    }

    /**
     * Resolves API key from environment (never from application.yml secrets defaults).
     */
    public Optional<String> resolveApiKey() {
        if (apiKeyEnvVar == null || apiKeyEnvVar.isBlank()) {
            return Optional.empty();
        }
        String value = System.getenv(apiKeyEnvVar);
        if (value == null || value.isBlank()) {
            value = System.getProperty(apiKeyEnvVar);
        }
        return value == null || value.isBlank() ? Optional.empty() : Optional.of(value.trim());
    }

    public String baseUrl() {
        return baseUrl;
    }

    public String defaultModel() {
        return defaultModel;
    }

    public Duration timeout() {
        return timeout;
    }

    public int maxRetries() {
        return maxRetries;
    }

    public Map<String, String> headers() {
        return headers;
    }

    public Map<String, String> extra() {
        return extra;
    }

    public static final class Builder {
        private final AIProviderId providerId;
        private boolean enabled = true;
        private String apiKeyEnvVar;
        private String baseUrl;
        private String defaultModel;
        private Duration timeout;
        private int maxRetries = 2;
        private Map<String, String> headers;
        private Map<String, String> extra;

        private Builder(AIProviderId providerId) {
            this.providerId = providerId;
        }

        public Builder enabled(boolean enabled) {
            this.enabled = enabled;
            return this;
        }

        public Builder apiKeyEnvVar(String apiKeyEnvVar) {
            this.apiKeyEnvVar = apiKeyEnvVar;
            return this;
        }

        public Builder baseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
            return this;
        }

        public Builder defaultModel(String defaultModel) {
            this.defaultModel = defaultModel;
            return this;
        }

        public Builder timeout(Duration timeout) {
            this.timeout = timeout;
            return this;
        }

        public Builder maxRetries(int maxRetries) {
            this.maxRetries = maxRetries;
            return this;
        }

        public Builder headers(Map<String, String> headers) {
            this.headers = headers;
            return this;
        }

        public Builder extra(Map<String, String> extra) {
            this.extra = extra;
            return this;
        }

        public AIProviderConfiguration build() {
            return new AIProviderConfiguration(this);
        }
    }
}
