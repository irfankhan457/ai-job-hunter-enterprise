package com.aijobhunter.aicareercoach.application.port;

import com.aijobhunter.aicareercoach.domain.model.CareerAiAuditEntry;
import java.util.List;
import java.util.UUID;

public interface CareerAiAuditRepositoryPort {

    CareerAiAuditEntry save(CareerAiAuditEntry entry);

    List<CareerAiAuditEntry> listByWorkspace(UUID tenantId, UUID workspaceId);
}
