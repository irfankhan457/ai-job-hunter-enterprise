package com.aijobhunter.companyintelligence.infrastructure.profile;

import com.aijobhunter.common.error.ApiException;
import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.companyintelligence.application.port.ProfileQueryPort;
import com.aijobhunter.companyintelligence.application.port.ProfileSnapshot;
import com.aijobhunter.profileintelligence.application.dto.ProfileDtos.ProfileResponse;
import com.aijobhunter.profileintelligence.application.service.CandidateProfileApplicationService;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

/**
 * Anti-corruption adapter: Profile Intelligence → local {@link ProfileSnapshot}.
 */
@Component("companyIntelligenceProfileQueryAdapter")
public class ProfileIntelligenceQueryAdapter implements ProfileQueryPort {

    private final CandidateProfileApplicationService profileService;

    public ProfileIntelligenceQueryAdapter(CandidateProfileApplicationService profileService) {
        this.profileService = profileService;
    }

    @Override
    public Optional<ProfileSnapshot> findProfile(UserPrincipal principal, UUID profileId) {
        try {
            ProfileResponse p = profileService.get(principal, profileId);
            return Optional.of(new ProfileSnapshot(p.id(), p.displayName(), p.headline()));
        } catch (ApiException ex) {
            if (ex.getStatus() != null && ex.getStatus().value() == 404) {
                return Optional.empty();
            }
            throw ex;
        }
    }
}
