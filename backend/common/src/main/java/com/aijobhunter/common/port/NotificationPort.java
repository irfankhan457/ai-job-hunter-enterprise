package com.aijobhunter.common.port;

import java.util.Map;
import java.util.UUID;

/**
 * Outbound notification port used by application use-cases.
 */
public interface NotificationPort {

    void notifyUser(UUID tenantId, UUID userId, String type, String title, Map<String, Object> payload);
}
