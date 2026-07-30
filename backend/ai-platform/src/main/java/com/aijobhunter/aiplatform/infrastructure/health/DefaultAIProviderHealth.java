package com.aijobhunter.aiplatform.infrastructure.health;

import com.aijobhunter.aiplatform.application.port.AIProviderHealth;
import com.aijobhunter.aiplatform.application.port.AIProviderRegistry;
import com.aijobhunter.aiplatform.domain.AIProviderId;
import com.aijobhunter.aiplatform.domain.provider.AIProvider;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.springframework.stereotype.Component;

@Component
public class DefaultAIProviderHealth implements AIProviderHealth {

    private final AIProviderRegistry registry;

    public DefaultAIProviderHealth(AIProviderRegistry registry) {
        this.registry = Objects.requireNonNull(registry);
    }

    @Override
    public HealthStatus check(AIProviderId id) {
        return registry
                .find(id)
                .map(this::statusOf)
                .orElse(HealthStatus.down("not registered"));
    }

    @Override
    public Map<AIProviderId, HealthStatus> checkAll() {
        Map<AIProviderId, HealthStatus> map = new LinkedHashMap<>();
        for (AIProvider p : registry.list()) {
            map.put(p.id(), statusOf(p));
        }
        return Map.copyOf(map);
    }

    private HealthStatus statusOf(AIProvider p) {
        if (!p.configuration().enabled()) {
            return HealthStatus.down("disabled");
        }
        if (!p.isAvailable()) {
            return HealthStatus.degraded("credentials missing or unavailable");
        }
        return HealthStatus.up();
    }
}
