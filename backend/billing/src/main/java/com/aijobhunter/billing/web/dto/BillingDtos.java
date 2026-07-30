package com.aijobhunter.billing.web.dto;

import com.aijobhunter.billing.domain.SubscriptionPlan;
import com.aijobhunter.billing.domain.SubscriptionStatus;
import com.aijobhunter.billing.domain.TenantSubscription;
import jakarta.validation.constraints.NotBlank;
import java.time.Instant;
import java.util.UUID;

public final class BillingDtos {

    private BillingDtos() {
    }

    public record PlanResponse(
            String code,
            String name,
            int maxMembers,
            long monthlyAiTokens,
            int maxJobSources
    ) {
        public static PlanResponse from(SubscriptionPlan plan) {
            return new PlanResponse(
                    plan.getCode(),
                    plan.getName(),
                    plan.getMaxMembers(),
                    plan.getMonthlyAiTokens(),
                    plan.getMaxJobSources());
        }
    }

    public record SubscriptionResponse(
            UUID id,
            String planCode,
            String planName,
            SubscriptionStatus status,
            Instant currentPeriodStart,
            Instant currentPeriodEnd,
            int maxMembers,
            long monthlyAiTokens
    ) {
        public static SubscriptionResponse from(TenantSubscription subscription, SubscriptionPlan plan) {
            return new SubscriptionResponse(
                    subscription.getId(),
                    plan.getCode(),
                    plan.getName(),
                    subscription.getStatus(),
                    subscription.getCurrentPeriodStart(),
                    subscription.getCurrentPeriodEnd(),
                    plan.getMaxMembers(),
                    plan.getMonthlyAiTokens());
        }
    }

    public record ChangePlanRequest(@NotBlank String planCode) {
    }
}
