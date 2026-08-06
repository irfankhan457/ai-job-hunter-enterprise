package com.aijobhunter.coverletterintelligence.application.port;

import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterAiAudit;
import java.util.List;
import java.util.UUID;

public interface CoverLetterAuditRepositoryPort {

    CoverLetterAiAudit save(CoverLetterAiAudit entry);

    List<CoverLetterAiAudit> listByWorkspace(UUID tenantId, UUID workspaceId);
}
