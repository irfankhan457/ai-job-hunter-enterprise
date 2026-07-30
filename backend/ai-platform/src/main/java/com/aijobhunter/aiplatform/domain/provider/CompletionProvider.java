package com.aijobhunter.aiplatform.domain.provider;

import com.aijobhunter.aiplatform.domain.AIRequest;
import com.aijobhunter.aiplatform.domain.AIResponse;

public interface CompletionProvider extends AIProvider {

    AIResponse complete(AIRequest request);
}
