package com.aijobhunter.billing.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.aijobhunter.billing.domain.SubscriptionPlan;
import com.aijobhunter.billing.domain.TenantSubscription;
import com.aijobhunter.billing.repo.SubscriptionPlanRepository;
import com.aijobhunter.billing.repo.TenantSubscriptionRepository;
import com.aijobhunter.common.port.TenantPlanPort;
import com.aijobhunter.common.security.UserPrincipal;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BillingApplicationServiceTest {

    private SubscriptionPlanRepository planRepository;
    private TenantSubscriptionRepository subscriptionRepository;
    private TenantPlanPort tenantPlanPort;
    private BillingApplicationService service;
    private UserPrincipal principal;

    @BeforeEach
    void setUp() {
        planRepository = mock(SubscriptionPlanRepository.class);
        subscriptionRepository = mock(TenantSubscriptionRepository.class);
        tenantPlanPort = mock(TenantPlanPort.class);
        service = new BillingApplicationService(
                planRepository,
                subscriptionRepository,
                tenantPlanPort,
                new StripeWebhookVerifier(),
                new ObjectMapper(),
                false,
                "");
        principal = new UserPrincipal(
                UUID.randomUUID(), UUID.randomUUID(), "u@t.com", "h", true, Set.of("ORG_OWNER"));
    }

    @Test
    void changePlanUpdatesTenantPort() {
        SubscriptionPlan pro = new SubscriptionPlan("pro", "Pro", 25, 500000, 20);
        TenantSubscription sub = new TenantSubscription(
                UUID.randomUUID(), principal.getTenantId(), "free", Instant.now(), Instant.now().plusSeconds(3600));
        when(planRepository.findById("pro")).thenReturn(Optional.of(pro));
        when(subscriptionRepository.findByTenantId(principal.getTenantId())).thenReturn(Optional.of(sub));

        var response = service.changePlan(principal, "pro");
        assertEquals("pro", response.planCode());
        verify(tenantPlanPort).updatePlanCode(principal.getTenantId(), "pro");
    }

    @Test
    void stripeWebhookIgnoredWhenDisabled() {
        var result = service.handleStripeWebhook("{}", null);
        assertEquals("ignored", result.get("status"));
    }
}
