package com.aijobhunter.coverletterintelligence.infrastructure.profile;

import com.aijobhunter.common.error.ApiException;
import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.coverletterintelligence.application.port.acl.ProfileQueryPort;
import com.aijobhunter.coverletterintelligence.application.port.acl.ProfileSnapshot;
import com.aijobhunter.profileintelligence.application.dto.ProfileDtos.ProfileResponse;
import com.aijobhunter.profileintelligence.application.port.CandidateProfileRepositoryPort;
import com.aijobhunter.profileintelligence.application.service.CandidateProfileApplicationService;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

/**
 * Anti-corruption adapter: Profile Intelligence → local {@link ProfileSnapshot}.
 */
@Component("coverLetterProfileQueryAdapter")
public class ProfileIntelligenceQueryAdapter implements ProfileQueryPort {

    private final CandidateProfileApplicationService profileService;
    private final CandidateProfileRepositoryPort profileRepository;

    public ProfileIntelligenceQueryAdapter(
            CandidateProfileApplicationService profileService, CandidateProfileRepositoryPort profileRepository) {
        this.profileService = profileService;
        this.profileRepository = profileRepository;
    }

    @Override
    public Optional<ProfileSnapshot> findProfile(UserPrincipal principal, UUID profileId) {
        try {
            return Optional.of(toSnapshot(profileService.get(principal, profileId)));
        } catch (ApiException ex) {
            if (ex.getStatus() != null && ex.getStatus().value() == 404) {
                return Optional.empty();
            }
            throw ex;
        }
    }

    @Override
    public Optional<ProfileSnapshot> findMyProfile(UserPrincipal principal) {
        return profileRepository
                .findByUserAndTenant(principal.getUserId(), principal.getTenantId())
                .map(p -> {
                    try {
                        return toSnapshot(profileService.get(principal, p.getId()));
                    } catch (ApiException ex) {
                        return new ProfileSnapshot(
                                p.getId(), p.getDisplayName(), p.getHeadline(), p.getYearsExperience(), List.of());
                    }
                });
    }

    private static ProfileSnapshot toSnapshot(ProfileResponse p) {
        List<String> skills = p.skills() == null
                ? List.of()
                : p.skills().stream()
                        .map(s -> s.name())
                        .filter(n -> n != null && !n.isBlank())
                        .toList();
        return new ProfileSnapshot(p.id(), p.displayName(), p.headline(), p.yearsExperience(), skills);
    }
}
