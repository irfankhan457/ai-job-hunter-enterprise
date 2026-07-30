package com.aijobhunter.billing.web;

import com.aijobhunter.billing.application.BillingApplicationService;
import com.aijobhunter.billing.web.dto.BillingDtos.ChangePlanRequest;
import com.aijobhunter.billing.web.dto.BillingDtos.PlanResponse;
import com.aijobhunter.billing.web.dto.BillingDtos.SubscriptionResponse;
import com.aijobhunter.common.security.Roles;
import com.aijobhunter.common.security.SecurityUtils;
import com.aijobhunter.common.web.ApiPaths;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.API_V1 + "/billing")
@Tag(name = "Billing", description = "Plans, subscription, Stripe webhook")
public class BillingController {

    private final BillingApplicationService billingApplicationService;

    public BillingController(BillingApplicationService billingApplicationService) {
        this.billingApplicationService = billingApplicationService;
    }

    @GetMapping("/plans")
    @PreAuthorize(Roles.HAS_ORG_MEMBER)
    @Operation(summary = "List active subscription plans")
    public List<PlanResponse> plans() {
        return billingApplicationService.listPlans();
    }

    @GetMapping("/subscription")
    @PreAuthorize(Roles.HAS_ORG_MEMBER)
    @Operation(summary = "Get current tenant subscription")
    public SubscriptionResponse subscription() {
        return billingApplicationService.current(SecurityUtils.requirePrincipal());
    }

    @PostMapping("/subscription/change-plan")
    @PreAuthorize(Roles.HAS_ORG_ADMIN)
    @Operation(summary = "Change tenant plan (admin)")
    public SubscriptionResponse changePlan(@Valid @RequestBody ChangePlanRequest request) {
        return billingApplicationService.changePlan(SecurityUtils.requirePrincipal(), request.planCode());
    }

    @PostMapping("/stripe/webhook")
    @SecurityRequirements
    @Operation(summary = "Stripe webhook receiver (HMAC verified when enabled)")
    public Map<String, String> stripeWebhook(
            @RequestBody String payload,
            @RequestHeader(value = "Stripe-Signature", required = false) String signature) {
        return billingApplicationService.handleStripeWebhook(payload, signature);
    }
}
