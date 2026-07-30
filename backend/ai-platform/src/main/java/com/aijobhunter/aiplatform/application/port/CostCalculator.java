package com.aijobhunter.aiplatform.application.port;

import com.aijobhunter.aiplatform.domain.AIProviderId;
import com.aijobhunter.aiplatform.domain.AIUsage;

public interface CostCalculator {

    AIUsage withCost(AIProviderId providerId, String model, AIUsage usage);
}
