package com.aijobhunter.profile.repo;

import com.aijobhunter.profile.domain.CandidateProfile;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CandidateProfileRepository extends JpaRepository<CandidateProfile, UUID> {

    /**
     * Loads the profile root only. Collection bags (skills, experiences, educations) use
     * {@code @Fetch(SUBSELECT)} so they initialize with separate queries inside the service transaction.
     * Do not add a multi-bag {@code @EntityGraph} — Hibernate rejects simultaneous bag fetches.
     */
    Optional<CandidateProfile> findByUserIdAndTenantIdAndDeletedAtIsNull(UUID userId, UUID tenantId);

    Optional<CandidateProfile> findByIdAndTenantIdAndDeletedAtIsNull(UUID id, UUID tenantId);

    boolean existsByUserIdAndTenantIdAndDeletedAtIsNull(UUID userId, UUID tenantId);
}
