package com.aijobhunter.jobintelligence.infrastructure.profile;

import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.jobintelligence.application.port.ProfileQueryPort;
import com.aijobhunter.jobintelligence.application.port.ProfileSnapshot;
import com.aijobhunter.profileintelligence.application.dto.ProfileDtos.ProfileResponse;
import com.aijobhunter.profileintelligence.application.service.CandidateProfileApplicationService;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Component;

/**
 * Anti-corruption adapter: Profile Intelligence DTO → local {@link ProfileSnapshot}.
 */
@Component("jobIntelligenceProfileQueryAdapter")
public class ProfileIntelligenceQueryAdapter implements ProfileQueryPort {

    private final CandidateProfileApplicationService profileService;

    public ProfileIntelligenceQueryAdapter(CandidateProfileApplicationService profileService) {
        this.profileService = profileService;
    }

    @Override
    public ProfileSnapshot getProfile(UserPrincipal principal, UUID profileId) {
        return toSnapshot(profileService.get(principal, profileId));
    }

    static ProfileSnapshot toSnapshot(ProfileResponse p) {
        List<String> skills = p.skills() == null
                ? List.of()
                : p.skills().stream().map(s -> s.name()).filter(n -> n != null && !n.isBlank()).toList();
        return new ProfileSnapshot(
                p.id(),
                p.displayName(),
                p.headline(),
                p.summary(),
                p.seniority() == null ? null : p.seniority().name(),
                p.yearsExperience(),
                skills);
    }
}
