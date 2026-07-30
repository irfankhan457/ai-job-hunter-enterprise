package com.aijobhunter.aiplatform.domain;

public final class AIError extends RuntimeException {

    private final String code;
    private final AIProviderId providerId;
    private final boolean retryable;

    public AIError(String code, String message, AIProviderId providerId, boolean retryable) {
        super(message);
        this.code = code == null ? "AI_ERROR" : code;
        this.providerId = providerId;
        this.retryable = retryable;
    }

    public AIError(String code, String message, AIProviderId providerId, boolean retryable, Throwable cause) {
        super(message, cause);
        this.code = code == null ? "AI_ERROR" : code;
        this.providerId = providerId;
        this.retryable = retryable;
    }

    public String code() {
        return code;
    }

    public AIProviderId providerId() {
        return providerId;
    }

    public boolean retryable() {
        return retryable;
    }

    public static AIError unavailable(AIProviderId id, String message) {
        return new AIError("AI_UNAVAILABLE", message, id, true);
    }

    public static AIError unauthorized(AIProviderId id) {
        return new AIError("AI_UNAUTHORIZED", "Missing or invalid API key for " + id, id, false);
    }

    public static AIError rateLimited(AIProviderId id) {
        return new AIError("AI_RATE_LIMITED", "Rate limited by " + id, id, true);
    }

    public static AIError timeout(AIProviderId id) {
        return new AIError("AI_TIMEOUT", "Timeout calling " + id, id, true);
    }
}
