package com.aijobhunter.ai.gateway;

public record LlmRequest(
        String feature,
        String systemPrompt,
        String userPrompt,
        double temperature,
        Integer maxTokens
) {
    public static LlmRequest of(String feature, String systemPrompt, String userPrompt) {
        return new LlmRequest(feature, systemPrompt, userPrompt, 0.3, 4096);
    }
}
