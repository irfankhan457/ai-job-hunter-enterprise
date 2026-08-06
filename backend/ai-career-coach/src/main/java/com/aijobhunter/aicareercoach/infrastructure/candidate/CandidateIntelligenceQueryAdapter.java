package com.aijobhunter.aicareercoach.infrastructure.candidate;

import com.aijobhunter.aicareercoach.application.port.acl.CandidateIntelligenceQueryPort;
import com.aijobhunter.aicareercoach.application.port.acl.CandidateIntelligenceSnapshot;
import com.aijobhunter.candidateintelligence.domain.model.IntelligenceAnalysisRecord;
import com.aijobhunter.common.security.UserPrincipal;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

/**
 * Anti-corruption adapter: Candidate Intelligence → local snapshot (latest analysis by profile).
 */
@Component("aiCareerCoachCandidateIntelligenceQueryAdapter")
public class CandidateIntelligenceQueryAdapter implements CandidateIntelligenceQueryPort {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Optional<CandidateIntelligenceSnapshot> findLatestAnalysis(UserPrincipal principal, UUID profileId) {
        if (profileId == null) {
            return Optional.empty();
        }
        List<IntelligenceAnalysisRecord> rows = entityManager
                .createQuery(
                        """
                        select r from IntelligenceAnalysisRecord r
                        where r.tenantId = :tenantId and r.profileId = :profileId and r.deletedAt is null
                        order by r.createdAt desc
                        """,
                        IntelligenceAnalysisRecord.class)
                .setParameter("tenantId", principal.getTenantId())
                .setParameter("profileId", profileId)
                .setMaxResults(1)
                .getResultList();
        if (rows.isEmpty()) {
            return Optional.empty();
        }
        IntelligenceAnalysisRecord r = rows.getFirst();
        if (!principal.getUserId().equals(r.getOwnerUserId())
                && !isElevated(principal)) {
            return Optional.empty();
        }
        return Optional.of(new CandidateIntelligenceSnapshot(
                r.getId(),
                r.getProfileId(),
                r.getPrimaryRole(),
                r.getSeniority(),
                r.getCareerStrengthScore(),
                List.of(),
                List.of()));
    }

    private static boolean isElevated(UserPrincipal principal) {
        return principal.getRoles().contains("ORG_OWNER")
                || principal.getRoles().contains("ORG_ADMIN")
                || principal.getRoles().contains("RECRUITER")
                || principal.getRoles().contains("PLATFORM_ADMIN");
    }
}
