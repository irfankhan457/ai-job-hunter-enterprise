package com.aijobhunter.billing.application;

import com.aijobhunter.billing.domain.SubscriptionPlan;
import com.aijobhunter.billing.domain.SubscriptionStatus;
import com.aijobhunter.billing.domain.TenantSubscription;
import com.aijobhunter.billing.repo.SubscriptionPlanRepository;
import com.aijobhunter.billing.repo.TenantSubscriptionRepository;
import com.aijobhunter.billing.web.dto.BillingDtos.PlanResponse;
import com.aijobhunter.billing.web.dto.BillingDtos.SubscriptionResponse;
import com.aijobhunter.common.error.ApiException;
import com.aijobhunter.common.port.TenantPlanPort;
import com.aijobhunter.common.security.UserPrincipal;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Application service (use-case layer) for billing and subscription lifecycle.
 */
@Service
public class BillingApplicationService {

    private static final Logger log = LoggerFactory.getLogger(BillingApplicationService.class);

    private final SubscriptionPlanRepository planRepository;
    private final TenantSubscriptionRepository subscriptionRepository;
    private final TenantPlanPort tenantPlanPort;
    private final StripeWebhookVerifier stripeWebhookVerifier;
    private final ObjectMapper objectMapper;
    private final boolean stripeEnabled;
    private final String stripeWebhookSecret;

    public BillingApplicationService(
            SubscriptionPlanRepository planRepository,
            TenantSubscriptionRepository subscriptionRepository,
            TenantPlanPort tenantPlanPort,
            StripeWebhookVerifier stripeWebhookVerifier,
            ObjectMapper objectMapper,
            @Value("${app.billing.stripe-enabled:false}") boolean stripeEnabled,
            @Value("${app.billing.stripe-webhook-secret:}") String stripeWebhookSecret) {
        this.planRepository = planRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.tenantPlanPort = tenantPlanPort;
        this.stripeWebhookVerifier = stripeWebhookVerifier;
        this.objectMapper = objectMapper;
        this.stripeEnabled = stripeEnabled;
        this.stripeWebhookSecret = stripeWebhookSecret;
    }

    @Transactional(readOnly = true)
    public List<PlanResponse> listPlans() {
        return planRepository.findByActiveTrueOrderByMaxMembersAsc().stream()
                .map(PlanResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public SubscriptionResponse current(UserPrincipal principal) {
        TenantSubscription subscription = requireSubscription(principal.getTenantId());
        SubscriptionPlan plan = requirePlan(subscription.getPlanCode());
        return SubscriptionResponse.from(subscription, plan);
    }

    @Transactional
    public SubscriptionResponse changePlan(UserPrincipal principal, String planCode) {
        SubscriptionPlan plan = planRepository
                .findById(planCode)
                .filter(SubscriptionPlan::isActive)
                .orElseThrow(() -> ApiException.notFound("Plan not found: " + planCode));
        TenantSubscription subscription = requireSubscription(principal.getTenantId());
        subscription.setPlanCode(plan.getCode());
        tenantPlanPort.updatePlanCode(principal.getTenantId(), plan.getCode());
        return SubscriptionResponse.from(subscription, plan);
    }

    @Transactional
    public Map<String, String> handleStripeWebhook(String payload, String signatureHeader) {
        if (!stripeEnabled) {
            log.info("Stripe webhook ignored because app.billing.stripe-enabled=false");
            return Map.of("status", "ignored", "reason", "stripe_disabled");
        }

        stripeWebhookVerifier.verify(payload, signatureHeader, stripeWebhookSecret);

        try {
            JsonNode root = objectMapper.readTree(payload);
            String type = root.path("type").asText("");
            JsonNode dataObject = root.path("data").path("object");
            return switch (type) {
                case "customer.subscription.updated", "customer.subscription.created" ->
                        handleSubscriptionUpsert(dataObject);
                case "customer.subscription.deleted" -> handleSubscriptionDeleted(dataObject);
                case "invoice.payment_failed" -> handlePaymentFailed(dataObject);
                default -> {
                    log.info("Stripe event acknowledged without domain change: {}", type);
                    yield Map.of("status", "acknowledged", "type", type);
                }
            };
        } catch (ApiException ex) {
            throw ex;
        } catch (Exception ex) {
            throw ApiException.badRequest("Invalid Stripe webhook payload: " + ex.getMessage());
        }
    }

    private Map<String, String> handleSubscriptionUpsert(JsonNode dataObject) {
        String stripeSubscriptionId = text(dataObject, "id");
        String stripeCustomerId = text(dataObject, "customer");
        String status = text(dataObject, "status");
        String planCode = resolvePlanCode(dataObject);
        UUID tenantId = resolveTenantId(dataObject, stripeCustomerId);

        TenantSubscription subscription = subscriptionRepository
                .findByTenantId(tenantId)
                .orElseGet(() -> new TenantSubscription(
                        UUID.randomUUID(),
                        tenantId,
                        planCode,
                        Instant.now(),
                        Instant.now().plusSeconds(30L * 24 * 3600)));

        subscription.setPlanCode(planCode);
        subscription.setStripeCustomerId(stripeCustomerId);
        subscription.setStripeSubscriptionId(stripeSubscriptionId);
        subscription.setStatus(mapStripeStatus(status));
        subscriptionRepository.save(subscription);
        tenantPlanPort.updatePlanCode(tenantId, planCode);

        return Map.of(
                "status", "processed",
                "tenantId", tenantId.toString(),
                "planCode", planCode,
                "subscriptionStatus", subscription.getStatus().name());
    }

    private Map<String, String> handleSubscriptionDeleted(JsonNode dataObject) {
        String stripeCustomerId = text(dataObject, "customer");
        UUID tenantId = resolveTenantId(dataObject, stripeCustomerId);
        TenantSubscription subscription = requireSubscription(tenantId);
        subscription.setStatus(SubscriptionStatus.CANCELLED);
        subscription.setPlanCode("free");
        tenantPlanPort.updatePlanCode(tenantId, "free");
        return Map.of("status", "processed", "action", "cancelled", "tenantId", tenantId.toString());
    }

    private Map<String, String> handlePaymentFailed(JsonNode dataObject) {
        String stripeCustomerId = text(dataObject, "customer");
        UUID tenantId = resolveTenantId(dataObject, stripeCustomerId);
        TenantSubscription subscription = requireSubscription(tenantId);
        subscription.setStatus(SubscriptionStatus.PAST_DUE);
        return Map.of("status", "processed", "action", "past_due", "tenantId", tenantId.toString());
    }

    private UUID resolveTenantId(JsonNode dataObject, String stripeCustomerId) {
        String metadataTenant = dataObject.path("metadata").path("tenant_id").asText(null);
        if (metadataTenant != null && !metadataTenant.isBlank()) {
            return UUID.fromString(metadataTenant);
        }
        if (stripeCustomerId == null || stripeCustomerId.isBlank()) {
            throw ApiException.notFound(
                    "Stripe payload missing customer id and metadata.tenant_id");
        }
        return subscriptionRepository
                .findByStripeCustomerId(stripeCustomerId)
                .map(TenantSubscription::getTenantId)
                .orElseThrow(() -> ApiException.notFound(
                        "No tenant mapped for Stripe customer " + stripeCustomerId
                                + ". Include metadata.tenant_id on the Stripe subscription."));
    }

    private String resolvePlanCode(JsonNode dataObject) {
        String metadataPlan = dataObject.path("metadata").path("plan_code").asText(null);
        if (metadataPlan != null && !metadataPlan.isBlank()) {
            return metadataPlan;
        }
        JsonNode item = dataObject.path("items").path("data");
        if (item.isArray() && item.size() > 0) {
            String nickname = item.get(0).path("price").path("nickname").asText(null);
            if (nickname != null && planRepository.existsById(nickname)) {
                return nickname;
            }
            String lookup = item.get(0).path("price").path("lookup_key").asText(null);
            if (lookup != null && planRepository.existsById(lookup)) {
                return lookup;
            }
        }
        return "pro";
    }

    private static SubscriptionStatus mapStripeStatus(String status) {
        if (status == null) {
            return SubscriptionStatus.ACTIVE;
        }
        return switch (status.toLowerCase()) {
            case "active" -> SubscriptionStatus.ACTIVE;
            case "past_due", "unpaid" -> SubscriptionStatus.PAST_DUE;
            case "canceled", "cancelled" -> SubscriptionStatus.CANCELLED;
            case "trialing" -> SubscriptionStatus.TRIALING;
            default -> SubscriptionStatus.ACTIVE;
        };
    }

    private TenantSubscription requireSubscription(UUID tenantId) {
        return subscriptionRepository
                .findByTenantId(tenantId)
                .orElseThrow(() -> ApiException.notFound("Subscription not found"));
    }

    private SubscriptionPlan requirePlan(String planCode) {
        return planRepository
                .findById(planCode)
                .orElseThrow(() -> ApiException.notFound("Plan not found"));
    }

    private static String text(JsonNode node, String field) {
        JsonNode value = node.path(field);
        return value.isMissingNode() || value.isNull() ? null : value.asText();
    }
}
