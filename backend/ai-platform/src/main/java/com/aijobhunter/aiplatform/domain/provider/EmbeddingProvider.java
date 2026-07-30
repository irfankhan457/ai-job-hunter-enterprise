package com.aijobhunter.aiplatform.domain.provider;

import java.util.List;

public interface EmbeddingProvider extends AIProvider {

    EmbeddingResult embed(EmbeddingRequest request);

    record EmbeddingRequest(String model, List<String> inputs) {
    }

    record EmbeddingResult(String model, List<float[]> vectors, int totalTokens) {
    }
}
