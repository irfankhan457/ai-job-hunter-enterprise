package com.aijobhunter.candidateintelligence.infrastructure.profile;

import com.aijobhunter.candidateintelligence.application.port.ProfileQueryPort;
import com.aijobhunter.candidateintelligence.application.port.ProfileSnapshot;
import com.aijobhunter.candidateintelligence.application.port.ProfileSnapshot.EducationSnapshot;
import com.aijobhunter.candidateintelligence.application.port.ProfileSnapshot.ExperienceSnapshot;
import com.aijobhunter.candidateintelligence.application.port.ProfileSnapshot.ProjectSnapshot;
import com.aijobhunter.candidateintelligence.application.port.ProfileSnapshot.SkillSnapshot;
import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.profileintelligence.application.dto.ProfileDtos.ProfileResponse;
import com.aijobhunter.profileintelligence.application.service.CandidateProfileApplicationService;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Component;

/**
 * Anti-corruption adapter: Profile Intelligence DTO → local {@link ProfileSnapshot}.
 */
@Component("candidateIntelligenceProfileQueryAdapter")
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
                        .map(e -> new ExperienceSnapshot(
                                e.title(), e.company(), e.startDate(), e.endDate(), e.current(), e.description()))
                        .toList();
        List<EducationSnapshot> educations = p.educations() == null
                ? List.of()
                : p.educations().stream()
                        .map(e -> new EducationSnapshot(
                                e.institution(), e.degree(), e.fieldOfStudy(), e.startDate(), e.endDate()))
                        .toList();
        List<ProjectSnapshot> projects = p.projects() == null
                ? List.of()
                : p.projects().stream()
                        .map(pr -> new ProjectSnapshot(pr.name(), pr.description(), pr.technologies()))
                        .toList();
        int socialCount = p.socialLinks() == null ? 0 : p.socialLinks().size();
        String seniority = p.seniority() == null ? null : p.seniority().name();
        return new ProfileSnapshot(
                p.id(),
                p.displayName(),
                p.headline(),
                p.summary(),
                p.email(),
                seniority,
                p.yearsExperience(),
                skills,
                experiences,
                educations,
                projects,
                socialCount);
    }
}
