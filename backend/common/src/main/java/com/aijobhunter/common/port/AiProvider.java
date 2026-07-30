package com.aijobhunter.common.port;

/**
 * Hexagonal outbound port for LLM providers.
 * Feature modules must depend on this (or higher-level ports), never on Spring AI types.
 */
public interface AiProvider {

    String id();

    AiCompletionResult complete(AiCompletionCommand command);

    record AiCompletionCommand(String feature, String systemPrompt, String userPrompt) {
    }

    record AiCompletionResult(String content, int promptTokens, int completionTokens, String model) {
    }
}
