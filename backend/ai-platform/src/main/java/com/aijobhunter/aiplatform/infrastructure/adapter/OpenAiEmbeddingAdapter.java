package com.aijobhunter.aiplatform.infrastructure.adapter;

import com.aijobhunter.aiplatform.domain.AIError;
import com.aijobhunter.aiplatform.domain.AIProviderCapabilities;
import com.aijobhunter.aiplatform.domain.AIProviderConfiguration;
import com.aijobhunter.aiplatform.domain.AIProviderId;
import com.aijobhunter.aiplatform.domain.provider.EmbeddingProvider;
import com.aijobhunter.aiplatform.infrastructure.http.HttpTransport;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class OpenAiEmbeddingAdapter implements EmbeddingProvider {

    public static final AIProviderId ID = AIProviderId.of("openai-embedding");

    private final AIProviderConfiguration configuration;
    private final HttpTransport transport;
    private final ObjectMapper mapper;

    public OpenAiEmbeddingAdapter(
            AIProviderConfiguration configuration, HttpTransport transport, ObjectMapper mapper) {
        this.configuration = configuration;
        this.transport = transport;
        this.mapper = mapper == null ? new ObjectMapper() : mapper;
    }

    public static AIProviderConfiguration defaultConfig() {
        return AIProviderConfiguration.builder(ID)
                .enabled(true)
                .apiKeyEnvVar("OPENAI_API_KEY")
                .baseUrl(envOr("OPENAI_BASE_URL", "https://api.openai.com/v1"))
                .defaultModel(envOr("OPENAI_EMBEDDING_MODEL", "text-embedding-3-small"))
                .build();
    }

    @Override
    public AIProviderId id() {
        return configuration.providerId();
    }

    @Override
    public AIProviderCapabilities capabilities() {
        return AIProviderCapabilities.of(false, false, true, false, Set.of(configuration.defaultModel()));
    }

    @Override
    public AIProviderConfiguration configuration() {
        return configuration;
    }

    @Override
    public boolean isAvailable() {
        return configuration.enabled() && configuration.resolveApiKey().isPresent();
    }

    @Override
    public EmbeddingResult embed(EmbeddingRequest request) {
        if (!isAvailable()) {
            throw AIError.unauthorized(id());
        }
        try {
            String model = request.model() == null ? configuration.defaultModel() : request.model();
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("model", model);
            body.put("input", request.inputs());
            String url = trim(configuration.baseUrl()) + "/embeddings";
            Map<String, String> headers = new LinkedHashMap<>();
            configuration.resolveApiKey().ifPresent(k -> headers.put("Authorization", "Bearer " + k));
            HttpTransport.HttpResult result =
                    transport.postJson(url, headers, mapper.writeValueAsString(body), Duration.ofSeconds(30));
            if (result.status() < 200 || result.status() >= 300) {
                throw new AIError("AI_EMBED_HTTP", "status=" + result.status(), id(), result.status() >= 500);
            }
            JsonNode root = mapper.readTree(result.body());
            List<float[]> vectors = new ArrayList<>();
            JsonNode data = root.get("data");
            if (data != null && data.isArray()) {
                for (JsonNode item : data) {
                    JsonNode emb = item.get("embedding");
                    if (emb != null && emb.isArray()) {
                        float[] v = new float[emb.size()];
                        for (int i = 0; i < emb.size(); i++) {
                            v[i] = (float) emb.get(i).asDouble();
                        }
                        vectors.add(v);
                    }
                }
            }
            int tokens = root.path("usage").path("total_tokens").asInt(0);
            return new EmbeddingResult(model, vectors, tokens);
        } catch (AIError e) {
            throw e;
        } catch (Exception e) {
            throw new AIError("AI_EMBED", e.getMessage(), id(), true, e);
        }
    }

    private static String trim(String base) {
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
