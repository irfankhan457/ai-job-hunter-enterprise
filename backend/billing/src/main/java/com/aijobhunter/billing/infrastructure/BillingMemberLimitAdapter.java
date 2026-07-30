package com.aijobhunter.billing.infrastructure;

import com.aijobhunter.billing.domain.SubscriptionPlan;
import com.aijobhunter.billing.domain.TenantSubscription;
import com.aijobhunter.billing.repo.SubscriptionPlanRepository;
import com.aijobhunter.billing.repo.TenantSubscriptionRepository;
import com.aijobhunter.common.error.ApiException;
import com.aijobhunter.common.port.MemberCountPort;
import com.aijobhunter.common.port.MemberLimitPort;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Billing adapter implementing the MemberLimitPort used by identity use-cases.
 */
@Component
public class BillingMemberLimitAdapter implements MemberLimitPort {

    private final TenantSubscriptionRepository subscriptionRepository;
    private final SubscriptionPlanRepository planRepository;
    private final MemberCountPort memberCountPort;

    public BillingMemberLimitAdapter(
            TenantSubscriptionRepository subscriptionRepository,
            SubscriptionPlanRepository planRepository,
            MemberCountPort memberCountPort) {
        this.subscriptionRepository = subscriptionRepository;
        this.planRepository = planRepository;
        this.memberCountPort = memberCountPort;
    }

    @Override
    @Transactional
    public void onTenantCreated(UUID tenantId, String planCode) {
        Instant start = Instant.now();
        Instant end = start.plus(30, ChronoUnit.DAYS);
        subscriptionRepository.save(new TenantSubscription(UUID.randomUUID(), tenantId, planCode, start, end));
    }

    @Override
    @Transactional(readOnly = true)
    public void assertCanAddMember(UUID tenantId) {
        TenantSubscription subscription = subscriptionRepository
                .findByTenantId(tenantId)
                .orElseThrow(() -> ApiException.badRequest("No subscription found for tenant"));
        SubscriptionPlan plan = planRepository
                .findById(subscription.getPlanCode())
                .orElseThrow(() -> ApiException.badRequest("Unknown plan: " + subscription.getPlanCode()));
        long members = memberCountPort.countActiveMembers(tenantId);
        if (members >= plan.getMaxMembers()) {
            throw ApiException.quotaExceeded(
                    "Member limit reached for plan '" + plan.getCode() + "' (" + plan.getMaxMembers() + ")");
        }
    }
}
