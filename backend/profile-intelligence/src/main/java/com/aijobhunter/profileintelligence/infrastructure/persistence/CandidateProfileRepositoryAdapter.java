package com.aijobhunter.profileintelligence.infrastructure.persistence;

import com.aijobhunter.profileintelligence.application.port.CandidateProfileRepositoryPort;
import com.aijobhunter.profileintelligence.domain.model.CandidateProfile;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class CandidateProfileRepositoryAdapter implements CandidateProfileRepositoryPort {

    private final SpringDataCandidateProfileRepository repository;

    public CandidateProfileRepositoryAdapter(SpringDataCandidateProfileRepository repository) {
        this.repository = repository;
    }

    @Override
    public CandidateProfile save(CandidateProfile profile) {
        return repository.save(profile);
    }

    @Override
    public Optional<CandidateProfile> findByIdAndTenant(UUID id, UUID tenantId) {
        return repository.findByIdAndTenantIdAndDeletedAtIsNull(id, tenantId);
    }

    @Override
    public Optional<CandidateProfile> findByUserAndTenant(UUID userId, UUID tenantId) {
        return repository.findByUserIdAndTenantIdAndDeletedAtIsNull(userId, tenantId);
    }

    @Override
    public boolean existsByUserAndTenant(UUID userId, UUID tenantId) {
        return repository.existsByUserIdAndTenantIdAndDeletedAtIsNull(userId, tenantId);
    }
}
