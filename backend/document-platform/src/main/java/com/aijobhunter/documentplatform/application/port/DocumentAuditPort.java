package com.aijobhunter.documentplatform.application.port;

import java.util.UUID;

public interface DocumentAuditPort {

    void record(UUID documentId, UUID tenantId, UUID actorUserId, String action, String details);
}
