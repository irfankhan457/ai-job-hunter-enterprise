package com.aijobhunter.billing.repo;

import com.aijobhunter.billing.domain.TenantSubscription;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TenantSubscriptionRepository extends JpaRepository<TenantSubscription, UUID> {
    Optional<TenantSubscription> findByTenantId(UUID tenantId);

    Optional<TenantSubscription> findByStripeCustomerId(String stripeCustomerId);
}
