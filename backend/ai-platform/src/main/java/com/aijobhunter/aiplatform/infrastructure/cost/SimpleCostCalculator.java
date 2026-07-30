package com.aijobhunter.aiplatform.infrastructure.cost;

import com.aijobhunter.aiplatform.application.port.CostCalculator;
import com.aijobhunter.aiplatform.domain.AIProviderId;
import com.aijobhunter.aiplatform.domain.AIUsage;
import java.util.Locale;
import java.util.Map;
import org.springframework.stereotype.Component;

/**
 * Rough USD cost table for observability (not billing-grade).
 */
@Component
public class SimpleCostCalculator implements CostCalculator {

    private static final Map<String, double[]> RATES = Map.of(
            // prompt per 1K, completion per 1K
            "openai", new double[] {0.005, 0.015},
            "gemini", new double[] {0.00025, 0.001},
            "claude", new double[] {0.003, 0.015},
            "ollama", new double[] {0.0, 0.0});

    @Override
    public AIUsage withCost(AIProviderId providerId, String model, AIUsage usage) {
        if (usage == null) {
            return AIUsage.empty();
        }
        double[] rate = RATES.getOrDefault(providerId.value().toLowerCase(Locale.ROOT), new double[] {0.001, 0.002});
        double cost = (usage.promptTokens() / 1000.0) * rate[0] + (usage.completionTokens() / 1000.0) * rate[1];
        return usage.withCost(cost);
    }
}
