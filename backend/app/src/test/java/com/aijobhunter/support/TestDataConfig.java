package com.aijobhunter.support;

import com.aijobhunter.ai.gateway.LlmProvider;
import com.aijobhunter.ai.gateway.LlmRequest;
import com.aijobhunter.ai.gateway.LlmResponse;
import com.aijobhunter.billing.domain.SubscriptionPlan;
import com.aijobhunter.billing.repo.SubscriptionPlanRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;

@TestConfiguration
@Profile("test")
public class TestDataConfig {

    private final SubscriptionPlanRepository planRepository;

    public TestDataConfig(SubscriptionPlanRepository planRepository) {
        this.planRepository = planRepository;
    }

    @PostConstruct
    void seedPlans() {
        if (!planRepository.existsById("free")) {
            planRepository.save(new SubscriptionPlan("free", "Free", 3, 50_000, 2));
        }
        if (!planRepository.existsById("pro")) {
            planRepository.save(new SubscriptionPlan("pro", "Pro", 25, 500_000, 20));
        }
        if (!planRepository.existsById("enterprise")) {
            planRepository.save(new SubscriptionPlan("enterprise", "Enterprise", 500, 5_000_000, 200));
        }
    }

    @Bean
    @Primary
    LlmProvider testLlmProvider() {
        return new LlmProvider() {
            @Override
            public String id() {
                return "spring-ai-xai";
            }

            @Override
            public LlmResponse complete(LlmRequest request) {
                if ("skill_extraction".equals(request.feature())) {
                    return new LlmResponse("[\"Java\",\"Spring Boot\"]", "test-model", 5, 5, id());
                }
                return new LlmResponse(
                        "Generated content for " + request.feature() + "\n- tailored",
                        "test-model",
                        10,
                        20,
                        id());
            }
        };
    }
}
