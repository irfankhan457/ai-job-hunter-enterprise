package com.aijobhunter.billing.repo;

import com.aijobhunter.billing.domain.SubscriptionPlan;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubscriptionPlanRepository extends JpaRepository<SubscriptionPlan, String> {
    List<SubscriptionPlan> findByActiveTrueOrderByMaxMembersAsc();
}
