package com.aijobhunter.common.port;

import java.util.UUID;

/**
 * Read port for counting active tenant members (billing quota checks).
 */
public interface MemberCountPort {

    long countActiveMembers(UUID tenantId);
}
