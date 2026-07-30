package com.aijobhunter.ai.gateway;

public record LlmResponse(
        String content,
        String model,
        int promptTokens,
        int completionTokens,
        String provider
) {
    public int totalTokens() {
        return promptTokens + completionTokens;
    }
}
