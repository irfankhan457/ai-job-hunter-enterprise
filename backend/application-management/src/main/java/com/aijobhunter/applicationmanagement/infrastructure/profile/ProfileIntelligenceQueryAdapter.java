package com.aijobhunter.applicationmanagement.infrastructure.profile;

import com.aijobhunter.applicationmanagement.application.port.ProfileQueryPort;
import com.aijobhunter.applicationmanagement.application.port.ProfileSnapshot;
import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.profileintelligence.application.service.CandidateProfileApplicationService;
import java.util.UUID;
import org.springframework.stereotype.Component;

/**
 * Anti-corruption adapter: Profile Intelligence → local {@link ProfileSnapshot}.
 */
@Component("applicationManagementProfileQueryAdapter")
public class ProfileIntelligenceQueryAdapter implements ProfileQueryPort {

    private final CandidateProfileApplicationService profileService;

    public ProfileIntelligenceQueryAdapter(CandidateProfileApplicationService profileService) {
        this.profileService = profileService;
    }

    @Override
    public ProfileSnapshot getProfile(UserPrincipal principal, UUID profileId) {
        return new ProfileSnapshot(profileService.get(principal, profileId).id());
    }
}
