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
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Google Gemini generateContent adapter. API key from env {@code GEMINI_API_KEY}.
 */
public final class GeminiChatAdapter extends AbstractChatAdapter {

    public static final AIProviderId ID = AIProviderId.of("gemini");

    public GeminiChatAdapter(
            AIProviderConfiguration configuration,
            HttpTransport transport,
            ObjectMapper mapper,
            TokenCounter tokenCounter,
            CostCalculator costCalculator) {
        super(
                configuration,
                AIProviderCapabilities.of(true, true, true, true, Set.of("gemini-1.5-flash", "gemini-1.5-pro")),
                transport,
                mapper,
                tokenCounter,
                costCalculator);
    }

    public static AIProviderConfiguration defaultConfig() {
        return AIProviderConfiguration.builder(ID)
                .enabled(true)
                .apiKeyEnvVar("GEMINI_API_KEY")
                .baseUrl(envOr(
                        "GEMINI_BASE_URL", "https://generativelanguage.googleapis.com/v1beta"))
                .defaultModel(envOr("GEMINI_MODEL", "gemini-1.5-flash"))
                .build();
    }

    @Override
    protected String chatUrl() {
        String base = trimSlash(configuration.baseUrl());
        String model = configuration.defaultModel();
        String key = configuration.resolveApiKey().orElse("");
        return base + "/models/" + model + ":generateContent?key=" + key;
    }

    @Override
    protected void applyAuth(Map<String, String> headers) {
        // Gemini uses query param API key (also supports header x-goog-api-key)
        configuration.resolveApiKey().ifPresent(k -> headers.put("x-goog-api-key", k));
    }

    @Override
    protected String buildRequestBody(AIRequest request) throws Exception {
        List<Map<String, Object>> contents = new ArrayList<>();
        StringBuilder user = new StringBuilder();
        request.systemPrompt().ifPresent(s -> user.append(s).append("\n\n"));
        request.userPrompt().ifPresent(user::append);
        for (AIRequest.ChatMessage m : request.messages()) {
            user.append(m.role()).append(": ").append(m.content()).append('\n');
        }
        contents.add(Map.of(
                "role",
                "user",
                "parts",
                List.of(Map.of("text", user.toString()))));
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("contents", contents);
        return mapper.writeValueAsString(body);
    }

    @Override
    protected AIResponse parseResponse(AIRequest request, String responseBody) throws Exception {
        JsonNode root = mapper.readTree(responseBody);
        String content = "";
        JsonNode candidates = root.get("candidates");
        if (candidates != null && candidates.isArray() && !candidates.isEmpty()) {
            content = candidates.get(0).path("content").path("parts").path(0).path("text").asText("");
        }
        return ok(request, resolveModel(request), content, estimateUsage(request, content));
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
