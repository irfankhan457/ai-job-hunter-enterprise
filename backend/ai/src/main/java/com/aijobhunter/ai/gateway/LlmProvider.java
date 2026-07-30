package com.aijobhunter.ai.gateway;

public interface LlmProvider {
    String id();

    LlmResponse complete(LlmRequest request);
}
