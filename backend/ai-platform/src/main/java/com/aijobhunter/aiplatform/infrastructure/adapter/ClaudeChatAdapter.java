package com.aijobhunter.aiplatform.infrastructure.adapter;

import com.aijobhunter.aiplatform.application.port.CostCalculator;
import com.aijobhunter.aiplatform.application.port.TokenCounter;
import com.aijobhunter.aiplatform.domain.AIProviderCapabilities;
import com.aijobhunter.aiplatform.domain.AIProviderConfiguration;
import com.aijobhunter.aiplatform.domain.AIProviderId;
import com.aijobhunter.aiplatform.domain.AIRequest;
import com.aijobhunter.aiplatform.domain.AIResponse;
import com.aijobhunter.aiplatform.domain.AIUsage;
import com.aijobhunter.aiplatform.infrastructure.http.HttpTransport;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Anthropic Claude Messages API adapter. API key from env {@code ANTHROPIC_API_KEY}.
 */
public final class ClaudeChatAdapter extends AbstractChatAdapter {

    public static final AIProviderId ID = AIProviderId.of("claude");

    public ClaudeChatAdapter(
            AIProviderConfiguration configuration,
            HttpTransport transport,
            ObjectMapper mapper,
            TokenCounter tokenCounter,
            CostCalculator costCalculator) {
        super(
                configuration,
                AIProviderCapabilities.of(
                        true, true, false, true, Set.of("claude-3-5-sonnet-latest", "claude-3-haiku-20240307")),
                transport,
                mapper,
                tokenCounter,
                costCalculator);
    }

    public static AIProviderConfiguration defaultConfig() {
        return AIProviderConfiguration.builder(ID)
                .enabled(true)
                .apiKeyEnvVar("ANTHROPIC_API_KEY")
                .baseUrl(envOr("ANTHROPIC_BASE_URL", "https://api.anthropic.com"))
                .defaultModel(envOr("ANTHROPIC_MODEL", "claude-3-5-sonnet-latest"))
                .build();
    }

    @Override
    protected String chatUrl() {
        return trimSlash(configuration.baseUrl()) + "/v1/messages";
    }

    @Override
    protected void applyAuth(Map<String, String> headers) {
        configuration.resolveApiKey().ifPresent(k -> headers.put("x-api-key", k));
        headers.put("anthropic-version", "2023-06-01");
    }

    @Override
    protected String buildRequestBody(AIRequest request) throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", resolveModel(request));
        body.put("max_tokens", request.maxTokens().orElse(1024));
        request.systemPrompt().ifPresent(s -> body.put("system", s));
        List<Map<String, String>> messages = new ArrayList<>();
        if (!request.messages().isEmpty()) {
            for (AIRequest.ChatMessage m : request.messages()) {
                String role = "assistant".equalsIgnoreCase(m.role()) ? "assistant" : "user";
                messages.add(Map.of("role", role, "content", m.content()));
            }
        } else {
            request.userPrompt().ifPresent(u -> messages.add(Map.of("role", "user", "content", u)));
        }
        body.put("messages", messages);
        return mapper.writeValueAsString(body);
    }

    @Override
    protected AIResponse parseResponse(AIRequest request, String responseBody) throws Exception {
        JsonNode root = mapper.readTree(responseBody);
        String content = "";
        JsonNode contentArr = root.get("content");
        if (contentArr != null && contentArr.isArray() && !contentArr.isEmpty()) {
            content = contentArr.get(0).path("text").asText("");
        }
        int prompt = root.path("usage").path("input_tokens").asInt(0);
        int completion = root.path("usage").path("output_tokens").asInt(0);
        AIUsage usage = prompt > 0 || completion > 0
                ? costCalculator.withCost(id(), resolveModel(request), AIUsage.of(prompt, completion))
                : estimateUsage(request, content);
        return ok(request, root.path("model").asText(resolveModel(request)), content, usage);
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
