package com.aijobhunter.profileintelligence.infrastructure.persistence;

import com.aijobhunter.profileintelligence.domain.model.CandidateProfile;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataCandidateProfileRepository extends JpaRepository<CandidateProfile, UUID> {

    Optional<CandidateProfile> findByIdAndTenantIdAndDeletedAtIsNull(UUID id, UUID tenantId);

    Optional<CandidateProfile> findByUserIdAndTenantIdAndDeletedAtIsNull(UUID userId, UUID tenantId);

    boolean existsByUserIdAndTenantIdAndDeletedAtIsNull(UUID userId, UUID tenantId);
}
