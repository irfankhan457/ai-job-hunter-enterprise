package com.aijobhunter.resumeparser.infrastructure.persistence;

import com.aijobhunter.resumeparser.application.port.ResumeParseRepositoryPort;
import com.aijobhunter.resumeparser.domain.model.ResumeParseRecord;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class ResumeParseRepositoryAdapter implements ResumeParseRepositoryPort {

    private final SpringDataResumeParseRepository repository;

    public ResumeParseRepositoryAdapter(SpringDataResumeParseRepository repository) {
        this.repository = repository;
    }

    @Override
    public ResumeParseRecord save(ResumeParseRecord record) {
        return repository.save(record);
    }

    @Override
    public Optional<ResumeParseRecord> findByIdAndTenant(UUID id, UUID tenantId) {
        return repository.findByIdAndTenantIdAndDeletedAtIsNull(id, tenantId);
    }
}
