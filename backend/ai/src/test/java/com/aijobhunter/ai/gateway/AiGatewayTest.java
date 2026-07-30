package com.aijobhunter.ai.gateway;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.aijobhunter.ai.config.AiProperties;
import com.aijobhunter.ai.domain.AiUsageEvent;
import com.aijobhunter.ai.repo.AiUsageEventRepository;
import com.aijobhunter.common.error.ApiException;
import com.aijobhunter.common.error.ErrorCode;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class AiGatewayTest {

    @Test
    void disabledThrows() {
        AiProperties properties = new AiProperties();
        properties.setEnabled(false);
        AiGateway gateway = new AiGateway(properties, List.of(), mock(AiUsageEventRepository.class));
        ApiException ex = assertThrows(
                ApiException.class,
                () -> gateway.complete(UUID.randomUUID(), LlmRequest.of("f", "s", "u")));
        assertEquals(ErrorCode.AI_DISABLED, ex.getCode());
    }

    @Test
    void quotaExceededThrows() {
        AiProperties properties = new AiProperties();
        properties.setEnabled(true);
        properties.setProvider("mock");
        properties.setMonthlyTokenLimit(10);

        LlmProvider provider = mock(LlmProvider.class);
        when(provider.id()).thenReturn("mock");

        AiUsageEventRepository usage = mock(AiUsageEventRepository.class);
        when(usage.sumTokensForTenantSince(any(), any())).thenReturn(100L);

        AiGateway gateway = new AiGateway(properties, List.of(provider), usage);
        ApiException ex = assertThrows(
                ApiException.class,
                () -> gateway.complete(UUID.randomUUID(), LlmRequest.of("f", "s", "u")));
        assertEquals(ErrorCode.QUOTA_EXCEEDED, ex.getCode());
    }

    @Test
    void successPersistsUsage() {
        AiProperties properties = new AiProperties();
        properties.setEnabled(true);
        properties.setProvider("mock");
        properties.setMonthlyTokenLimit(1_000_000);

        LlmProvider provider = mock(LlmProvider.class);
        when(provider.id()).thenReturn("mock");
        when(provider.complete(any())).thenReturn(new LlmResponse("ok", "m", 3, 7, "mock"));

        AiUsageEventRepository usage = mock(AiUsageEventRepository.class);
        when(usage.sumTokensForTenantSince(any(), any())).thenReturn(0L);
        when(usage.save(any(AiUsageEvent.class))).thenAnswer(inv -> inv.getArgument(0));

        AiGateway gateway = new AiGateway(properties, List.of(provider), usage);
        LlmResponse response = gateway.complete(UUID.randomUUID(), LlmRequest.of("feature", "sys", "user"));
        assertEquals("ok", response.content());
        verify(usage).save(any(AiUsageEvent.class));
    }
}
