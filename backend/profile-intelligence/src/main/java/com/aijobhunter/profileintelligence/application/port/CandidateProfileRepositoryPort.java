package com.aijobhunter.profileintelligence.application.port;

import com.aijobhunter.profileintelligence.domain.model.CandidateProfile;
import java.util.Optional;
import java.util.UUID;

public interface CandidateProfileRepositoryPort {

    CandidateProfile save(CandidateProfile profile);

    Optional<CandidateProfile> findByIdAndTenant(UUID id, UUID tenantId);

    Optional<CandidateProfile> findByUserAndTenant(UUID userId, UUID tenantId);

    boolean existsByUserAndTenant(UUID userId, UUID tenantId);
}
