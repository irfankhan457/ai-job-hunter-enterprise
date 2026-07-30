package com.aijobhunter.common.port;

import java.util.UUID;

/**
 * Outbound port for updating a tenant's commercial plan code.
 * Implemented by the identity persistence adapter.
 */
public interface TenantPlanPort {

    void updatePlanCode(UUID tenantId, String planCode);
}
