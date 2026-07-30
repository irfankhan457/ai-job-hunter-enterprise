package com.aijobhunter.common.port;

import java.util.UUID;

/**
 * Outbound port from identity use-cases into billing.
 * Implemented by the billing module (Dependency Inversion).
 */
public interface MemberLimitPort {

    void onTenantCreated(UUID tenantId, String planCode);

    void assertCanAddMember(UUID tenantId);
}
