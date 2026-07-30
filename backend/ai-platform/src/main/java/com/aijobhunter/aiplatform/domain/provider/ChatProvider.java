package com.aijobhunter.aiplatform.domain.provider;

import com.aijobhunter.aiplatform.domain.AIRequest;
import com.aijobhunter.aiplatform.domain.AIResponse;

public interface ChatProvider extends AIProvider {

    AIResponse chat(AIRequest request);
}
