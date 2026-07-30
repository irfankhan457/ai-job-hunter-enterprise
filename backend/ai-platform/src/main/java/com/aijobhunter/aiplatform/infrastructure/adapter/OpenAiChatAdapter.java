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
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * OpenAI Chat Completions adapter. API key from env {@code OPENAI_API_KEY}.
 */
public final class OpenAiChatAdapter extends AbstractChatAdapter {

    public static final AIProviderId ID = AIProviderId.of("openai");

    public OpenAiChatAdapter(
            AIProviderConfiguration configuration,
            HttpTransport transport,
            ObjectMapper mapper,
            TokenCounter tokenCounter,
            CostCalculator costCalculator) {
        super(
                configuration,
                AIProviderCapabilities.of(true, true, false, true, Set.of("gpt-4o-mini", "gpt-4o")),
                transport,
                mapper,
                tokenCounter,
                costCalculator);
    }

    public static AIProviderConfiguration defaultConfig() {
        return AIProviderConfiguration.builder(ID)
                .enabled(true)
                .apiKeyEnvVar("OPENAI_API_KEY")
                .baseUrl(envOr("OPENAI_BASE_URL", "https://api.openai.com/v1"))
                .defaultModel(envOr("OPENAI_MODEL", "gpt-4o-mini"))
                .build();
    }

    @Override
    protected String chatUrl() {
        String base = configuration.baseUrl().endsWith("/")
                ? configuration.baseUrl().substring(0, configuration.baseUrl().length() - 1)
                : configuration.baseUrl();
        return base + "/chat/completions";
    }

    @Override
    protected String buildRequestBody(AIRequest request) throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", resolveModel(request));
        body.put("messages", toOpenAiStyleMessages(request));
        request.temperature().ifPresent(t -> body.put("temperature", t));
        request.maxTokens().ifPresent(m -> body.put("max_tokens", m));
        return mapper.writeValueAsString(body);
    }

    @Override
    protected AIResponse parseResponse(AIRequest request, String responseBody) throws Exception {
        JsonNode root = mapper.readTree(responseBody);
        String content = textAt(root, "choices", "0", "message", "content");
        if (content == null) {
            JsonNode choices = root.get("choices");
            if (choices != null && choices.isArray() && !choices.isEmpty()) {
                content = choices.get(0).path("message").path("content").asText("");
            } else {
                content = "";
            }
        }
        int prompt = root.path("usage").path("prompt_tokens").asInt(0);
        int completion = root.path("usage").path("completion_tokens").asInt(0);
        AIUsage usage = prompt > 0 || completion > 0
                ? costCalculator.withCost(id(), resolveModel(request), AIUsage.of(prompt, completion))
                : estimateUsage(request, content);
        return ok(request, root.path("model").asText(resolveModel(request)), content, usage);
    }

    private static String envOr(String key, String def) {
        String v = System.getenv(key);
        if (v == null || v.isBlank()) {
            v = System.getProperty(key);
        }
        return v == null || v.isBlank() ? def : v.trim();
    }
}
