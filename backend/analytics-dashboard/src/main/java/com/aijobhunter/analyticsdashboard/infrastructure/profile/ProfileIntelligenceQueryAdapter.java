package com.aijobhunter.analyticsdashboard.infrastructure.profile;

import com.aijobhunter.analyticsdashboard.application.port.ProfileQueryPort;
import com.aijobhunter.analyticsdashboard.application.port.ProfileSnapshot;
import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.profileintelligence.application.port.CandidateProfileRepositoryPort;
import java.util.Optional;
import org.springframework.stereotype.Component;

/**
 * Anti-corruption adapter: Profile Intelligence → local {@link ProfileSnapshot}.
 */
@Component("analyticsDashboardProfileQueryAdapter")
public class ProfileIntelligenceQueryAdapter implements ProfileQueryPort {

    private final CandidateProfileRepositoryPort profileRepository;

    public ProfileIntelligenceQueryAdapter(CandidateProfileRepositoryPort profileRepository) {
        this.profileRepository = profileRepository;
    }

    @Override
    public Optional<ProfileSnapshot> findMyProfile(UserPrincipal principal) {
        return profileRepository
                .findByUserAndTenant(principal.getUserId(), principal.getTenantId())
                .map(p -> new ProfileSnapshot(
                        p.getId(), p.getDisplayName(), p.getHeadline(), p.getYearsExperience()));
    }
}
