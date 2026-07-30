package com.aijobhunter.aiplatform.infrastructure.adapter;

import com.aijobhunter.aiplatform.application.port.CostCalculator;
import com.aijobhunter.aiplatform.application.port.TokenCounter;
import com.aijobhunter.aiplatform.domain.AIProviderCapabilities;
import com.aijobhunter.aiplatform.domain.AIProviderConfiguration;
import com.aijobhunter.aiplatform.domain.AIProviderId;
import com.aijobhunter.aiplatform.domain.AIRequest;
import com.aijobhunter.aiplatform.domain.AIResponse;
import com.aijobhunter.aiplatform.infrastructure.http.HttpTransport;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Ollama local OpenAI-compatible chat adapter. Optional key from {@code OLLAMA_API_KEY}.
 * Base URL from {@code OLLAMA_BASE_URL} (default http://127.0.0.1:11434).
 */
public final class OllamaChatAdapter extends AbstractChatAdapter {

    public static final AIProviderId ID = AIProviderId.of("ollama");

    public OllamaChatAdapter(
            AIProviderConfiguration configuration,
            HttpTransport transport,
            ObjectMapper mapper,
            TokenCounter tokenCounter,
            CostCalculator costCalculator) {
        super(
                configuration,
                AIProviderCapabilities.of(true, true, true, true, Set.of("llama3.2", "mistral")),
                transport,
                mapper,
                tokenCounter,
                costCalculator);
    }

    public static AIProviderConfiguration defaultConfig() {
        return AIProviderConfiguration.builder(ID)
                .enabled(true)
                .apiKeyEnvVar("OLLAMA_API_KEY") // optional
                .baseUrl(envOr("OLLAMA_BASE_URL", "http://127.0.0.1:11434"))
                .defaultModel(envOr("OLLAMA_MODEL", "llama3.2"))
                .build();
    }

    @Override
    public boolean isAvailable() {
        // Ollama typically runs without a key; availability is "enabled"
        return configuration.enabled();
    }

    @Override
    protected String chatUrl() {
        return trimSlash(configuration.baseUrl()) + "/api/chat";
    }

    @Override
    protected void applyAuth(Map<String, String> headers) {
        configuration.resolveApiKey().ifPresent(k -> headers.put("Authorization", "Bearer " + k));
    }

    @Override
    protected String buildRequestBody(AIRequest request) throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", resolveModel(request));
        body.put("stream", false);
        body.put("messages", toOpenAiStyleMessages(request));
        return mapper.writeValueAsString(body);
    }

    @Override
    protected AIResponse parseResponse(AIRequest request, String responseBody) throws Exception {
        JsonNode root = mapper.readTree(responseBody);
        String content = root.path("message").path("content").asText("");
        if (content.isEmpty()) {
            content = root.path("response").asText("");
        }
        return ok(request, root.path("model").asText(resolveModel(request)), content, estimateUsage(request, content));
    }

    private static String trimSlash(String base) {
        return base.endsWith("/") ? base.substring(0, base.length() - 1) : base;
    }

    private static String envOr(String key, String def) {
        String v = System.getenv(key);
        if (v == null || v.isBlank()) {
            v = System.getProperty(key);
        }
        return v == null || v.isBlank() ? def : v.trim();
    }
}
