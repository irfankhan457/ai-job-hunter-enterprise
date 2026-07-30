package com.aijobhunter.resumeoptimizer.infrastructure.profile;

import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.profileintelligence.application.dto.ProfileDtos.ProfileResponse;
import com.aijobhunter.profileintelligence.application.service.CandidateProfileApplicationService;
import com.aijobhunter.resumeoptimizer.application.port.ProfileQueryPort;
import com.aijobhunter.resumeoptimizer.application.port.ProfileSnapshot;
import com.aijobhunter.resumeoptimizer.application.port.ProfileSnapshot.ExperienceSnapshot;
import com.aijobhunter.resumeoptimizer.application.port.ProfileSnapshot.ProjectSnapshot;
import com.aijobhunter.resumeoptimizer.application.port.ProfileSnapshot.SkillSnapshot;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Component;

/**
 * Anti-corruption adapter: Profile Intelligence DTO → local {@link ProfileSnapshot}.
 */
@Component("resumeOptimizerProfileQueryAdapter")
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
        List<SkillSnapshot> skills = p.skills() == null
                ? List.of()
                : p.skills().stream().map(s -> new SkillSnapshot(s.name())).toList();
        List<ExperienceSnapshot> experiences = p.experiences() == null
                ? List.of()
                : p.experiences().stream()
                        .map(e -> new ExperienceSnapshot(e.title(), e.company(), e.description()))
                        .toList();
        List<ProjectSnapshot> projects = p.projects() == null
                ? List.of()
                : p.projects().stream()
                        .map(pr -> new ProjectSnapshot(pr.name(), pr.description()))
                        .toList();
        return new ProfileSnapshot(
                p.id(),
                p.displayName(),
                p.headline(),
                p.summary(),
                p.email(),
                p.phone(),
                p.location(),
                skills,
                experiences,
                projects);
    }
}
