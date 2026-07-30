package com.aijobhunter.identity.infrastructure;

import com.aijobhunter.common.error.ApiException;
import com.aijobhunter.common.port.TenantPlanPort;
import com.aijobhunter.identity.domain.Tenant;
import com.aijobhunter.identity.repo.TenantRepository;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class TenantPlanAdapter implements TenantPlanPort {

    private final TenantRepository tenantRepository;

    public TenantPlanAdapter(TenantRepository tenantRepository) {
        this.tenantRepository = tenantRepository;
    }

    @Override
    @Transactional
    public void updatePlanCode(UUID tenantId, String planCode) {
        Tenant tenant = tenantRepository
                .findById(tenantId)
                .orElseThrow(() -> ApiException.notFound("Tenant not found"));
        tenant.setPlanCode(planCode);
    }
}
