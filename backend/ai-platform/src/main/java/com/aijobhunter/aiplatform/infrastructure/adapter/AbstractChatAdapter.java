package com.aijobhunter.aiplatform.infrastructure.adapter;

import com.aijobhunter.aiplatform.application.port.CostCalculator;
import com.aijobhunter.aiplatform.application.port.TokenCounter;
import com.aijobhunter.aiplatform.domain.AIError;
import com.aijobhunter.aiplatform.domain.AIProviderCapabilities;
import com.aijobhunter.aiplatform.domain.AIProviderConfiguration;
import com.aijobhunter.aiplatform.domain.AIProviderId;
import com.aijobhunter.aiplatform.domain.AIRequest;
import com.aijobhunter.aiplatform.domain.AIResponse;
import com.aijobhunter.aiplatform.domain.AIUsage;
import com.aijobhunter.aiplatform.domain.provider.ChatProvider;
import com.aijobhunter.aiplatform.domain.provider.CompletionProvider;
import com.aijobhunter.aiplatform.domain.provider.StreamingProvider;
import com.aijobhunter.aiplatform.infrastructure.http.HttpTransport;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Shared HTTP chat adapter base. Subclasses map provider-specific request/response JSON.
 */
public abstract class AbstractChatAdapter implements ChatProvider, CompletionProvider, StreamingProvider {

    protected final AIProviderConfiguration configuration;
    protected final AIProviderCapabilities capabilities;
    protected final HttpTransport transport;
    protected final ObjectMapper mapper;
    protected final TokenCounter tokenCounter;
    protected final CostCalculator costCalculator;

    protected AbstractChatAdapter(
            AIProviderConfiguration configuration,
            AIProviderCapabilities capabilities,
            HttpTransport transport,
            ObjectMapper mapper,
            TokenCounter tokenCounter,
            CostCalculator costCalculator) {
        this.configuration = Objects.requireNonNull(configuration);
        this.capabilities = Objects.requireNonNull(capabilities);
        this.transport = Objects.requireNonNull(transport);
        this.mapper = mapper == null ? new ObjectMapper() : mapper;
        this.tokenCounter = tokenCounter;
        this.costCalculator = costCalculator;
    }

    @Override
    public AIProviderId id() {
        return configuration.providerId();
    }

    @Override
    public AIProviderCapabilities capabilities() {
        return capabilities;
    }

    @Override
    public AIProviderConfiguration configuration() {
        return configuration;
    }

    @Override
    public boolean isAvailable() {
        if (!configuration.enabled()) {
            return false;
        }
        if (configuration.apiKeyEnvVar().isPresent()) {
            return configuration.resolveApiKey().isPresent();
        }
        return true; // e.g. Ollama may not need a key
    }

    @Override
    public AIResponse chat(AIRequest request) {
        return invoke(request);
    }

    @Override
    public AIResponse complete(AIRequest request) {
        return invoke(request);
    }

    @Override
    public AIResponse stream(AIRequest request, Consumer<String> onChunk) {
        // Default non-SSE: single-shot then emit full content as one chunk
        AIResponse response = invoke(request);
        if (onChunk != null && response.content() != null && !response.content().isEmpty()) {
            onChunk.accept(response.content());
        }
        return response;
    }

    protected AIResponse invoke(AIRequest request) {
        if (!isAvailable()) {
            throw AIError.unauthorized(id());
        }
        try {
            String url = chatUrl();
            String body = buildRequestBody(request);
            Map<String, String> headers = new LinkedHashMap<>(configuration.headers());
            applyAuth(headers);
            HttpTransport.HttpResult result =
                    transport.postJson(url, headers, body, configuration.timeout());
            if (result.status() == 401 || result.status() == 403) {
                throw AIError.unauthorized(id());
            }
            if (result.status() == 429) {
                throw AIError.rateLimited(id());
            }
            if (result.status() >= 500) {
                throw AIError.unavailable(id(), "Upstream " + id() + " status=" + result.status());
            }
            if (result.status() < 200 || result.status() >= 300) {
                throw new AIError(
                        "AI_HTTP_" + result.status(),
                        "Provider error: " + result.status() + " " + truncate(result.body()),
                        id(),
                        result.status() >= 500);
            }
            return parseResponse(request, result.body());
        } catch (AIError e) {
            throw e;
        } catch (Exception e) {
            throw new AIError("AI_TRANSPORT", e.getMessage(), id(), true, e);
        }
    }

    protected abstract String chatUrl();

    protected abstract String buildRequestBody(AIRequest request) throws Exception;

    protected abstract AIResponse parseResponse(AIRequest request, String responseBody) throws Exception;

    protected void applyAuth(Map<String, String> headers) {
        configuration.resolveApiKey().ifPresent(key -> headers.put("Authorization", "Bearer " + key));
    }

    protected String resolveModel(AIRequest request) {
        return request.model().orElse(configuration.defaultModel());
    }

    protected List<Map<String, String>> toOpenAiStyleMessages(AIRequest request) {
        List<Map<String, String>> messages = new ArrayList<>();
        request.systemPrompt()
                .filter(s -> !s.isBlank())
                .ifPresent(s -> messages.add(Map.of("role", "system", "content", s)));
        if (!request.messages().isEmpty()) {
            for (AIRequest.ChatMessage m : request.messages()) {
                messages.add(Map.of("role", m.role(), "content", m.content()));
            }
        } else {
            request.userPrompt()
                    .ifPresent(u -> messages.add(Map.of("role", "user", "content", u)));
        }
        return messages;
    }

    protected AIUsage estimateUsage(AIRequest request, String content) {
        int prompt = 0;
        if (tokenCounter != null) {
            prompt += tokenCounter.count(request.systemPrompt().orElse(""));
            prompt += tokenCounter.count(request.userPrompt().orElse(""));
            for (AIRequest.ChatMessage m : request.messages()) {
                prompt += tokenCounter.count(m.content());
            }
        }
        int completion = tokenCounter == null ? 0 : tokenCounter.count(content);
        AIUsage usage = AIUsage.of(prompt, completion);
        if (costCalculator != null) {
            return costCalculator.withCost(id(), resolveModel(request), usage);
        }
        return usage;
    }

    protected AIResponse ok(AIRequest request, String model, String content, AIUsage usage) {
        return new AIResponse(
                request.requestId(), id(), model, content, usage, Instant.now(), Map.of("provider", id().value()));
    }

    protected static String textAt(JsonNode node, String... path) {
        JsonNode cur = node;
        for (String p : path) {
            if (cur == null) {
                return null;
            }
            cur = cur.get(p);
        }
        return cur == null || cur.isNull() ? null : cur.asText();
    }

    private static String truncate(String s) {
        if (s == null) {
            return "";
        }
        return s.length() <= 200 ? s : s.substring(0, 200);
    }
}
