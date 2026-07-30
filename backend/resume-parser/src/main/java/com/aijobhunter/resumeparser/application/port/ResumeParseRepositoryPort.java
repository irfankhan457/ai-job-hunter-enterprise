package com.aijobhunter.resumeparser.application.port;

import com.aijobhunter.resumeparser.domain.model.ResumeParseRecord;
import java.util.Optional;
import java.util.UUID;

public interface ResumeParseRepositoryPort {

    ResumeParseRecord save(ResumeParseRecord record);

    Optional<ResumeParseRecord> findByIdAndTenant(UUID id, UUID tenantId);
}
