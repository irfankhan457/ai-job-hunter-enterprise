package com.aijobhunter.ai.gateway;

import com.aijobhunter.ai.config.AiProperties;
import com.aijobhunter.ai.domain.AiUsageEvent;
import com.aijobhunter.ai.repo.AiUsageEventRepository;
import com.aijobhunter.common.error.ApiException;
import com.aijobhunter.common.error.ErrorCode;
import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AiGateway {

    private final AiProperties properties;
    private final Map<String, LlmProvider> providers;
    private final AiUsageEventRepository usageEventRepository;

    public AiGateway(
            AiProperties properties,
            List<LlmProvider> providerList,
            AiUsageEventRepository usageEventRepository) {
        this.properties = properties;
        this.providers = providerList.stream()
                .collect(Collectors.toMap(LlmProvider::id, Function.identity(), (a, b) -> a));
        this.usageEventRepository = usageEventRepository;
    }

    @Transactional
    public LlmResponse complete(UUID tenantId, LlmRequest request) {
        if (!properties.isEnabled()) {
            throw new ApiException(ErrorCode.AI_DISABLED, HttpStatus.SERVICE_UNAVAILABLE, "AI features are disabled");
        }
        assertWithinQuota(tenantId);

        LlmProvider provider = providers.get(properties.getProvider());
        if (provider == null && !providers.isEmpty()) {
            provider = providers.values().iterator().next();
        }
        if (provider == null) {
            throw new ApiException(
                    ErrorCode.AI_PROVIDER_ERROR,
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "No Spring AI LLM provider is available. Configure spring.ai.openai.* / XAI_API_KEY.");
        }

        LlmResponse response = provider.complete(request);
        usageEventRepository.save(new AiUsageEvent(
                UUID.randomUUID(),
                tenantId,
                request.feature(),
                response.model(),
                response.provider(),
                response.promptTokens(),
                response.completionTokens()));
        return response;
    }

    @Transactional(readOnly = true)
    public void assertWithinQuota(UUID tenantId) {
        Instant start = YearMonth.now(ZoneOffset.UTC).atDay(1).atStartOfDay().toInstant(ZoneOffset.UTC);
        long used = usageEventRepository.sumTokensForTenantSince(tenantId, start);
        if (used >= properties.getMonthlyTokenLimit()) {
            throw ApiException.quotaExceeded(
                    "Monthly AI token limit reached (" + properties.getMonthlyTokenLimit() + "). Upgrade plan or wait for next cycle.");
        }
    }

    @Transactional(readOnly = true)
    public long tokensUsedThisMonth(UUID tenantId) {
        Instant start = YearMonth.now(ZoneOffset.UTC).atDay(1).atStartOfDay().toInstant(ZoneOffset.UTC);
        return usageEventRepository.sumTokensForTenantSince(tenantId, start);
    }
}
