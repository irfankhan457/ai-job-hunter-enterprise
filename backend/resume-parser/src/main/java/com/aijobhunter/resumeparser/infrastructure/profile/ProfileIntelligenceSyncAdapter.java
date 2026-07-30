package com.aijobhunter.resumeparser.infrastructure.profile;

import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.profileintelligence.application.dto.ProfileDtos.CertificationRequest;
import com.aijobhunter.profileintelligence.application.dto.ProfileDtos.CreateProfileRequest;
import com.aijobhunter.profileintelligence.application.dto.ProfileDtos.EducationRequest;
import com.aijobhunter.profileintelligence.application.dto.ProfileDtos.ExperienceRequest;
import com.aijobhunter.profileintelligence.application.dto.ProfileDtos.LanguageRequest;
import com.aijobhunter.profileintelligence.application.dto.ProfileDtos.ProjectRequest;
import com.aijobhunter.profileintelligence.application.dto.ProfileDtos.ResumeMetadataRequest;
import com.aijobhunter.profileintelligence.application.dto.ProfileDtos.SkillRequest;
import com.aijobhunter.profileintelligence.application.dto.ProfileDtos.SocialLinkRequest;
import com.aijobhunter.profileintelligence.application.dto.ProfileDtos.UpdateProfileRequest;
import com.aijobhunter.profileintelligence.application.port.CandidateProfileRepositoryPort;
import com.aijobhunter.profileintelligence.application.service.CandidateProfileApplicationService;
import com.aijobhunter.profileintelligence.domain.model.SkillProficiency;
import com.aijobhunter.profileintelligence.domain.model.SocialPlatform;
import com.aijobhunter.resumeparser.application.port.ProfileSyncPort;
import com.aijobhunter.resumeparser.domain.model.CandidateResumeModel;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

/**
 * Maps deterministic parse output into Profile Intelligence create/update APIs.
 */
@Component
public class ProfileIntelligenceSyncAdapter implements ProfileSyncPort {

    private final CandidateProfileApplicationService profileService;
    private final CandidateProfileRepositoryPort profileRepository;

    public ProfileIntelligenceSyncAdapter(
            CandidateProfileApplicationService profileService,
            CandidateProfileRepositoryPort profileRepository) {
        this.profileService = profileService;
        this.profileRepository = profileRepository;
    }

    @Override
    public Optional<UUID> syncToProfile(UserPrincipal principal, CandidateResumeModel resume, UUID documentId) {
        String displayName = resume.getFullName() == null || resume.getFullName().isBlank()
                ? principal.getUsername()
                : resume.getFullName();

        List<SkillRequest> skills = new ArrayList<>();
        for (String s : resume.getSkills()) {
            skills.add(new SkillRequest(null, s, skillCategory(resume, s), SkillProficiency.INTERMEDIATE, null));
        }
        List<ExperienceRequest> experiences = resume.getExperience().stream()
                .map(e -> new ExperienceRequest(
                        null,
                        e.designation() == null ? "Role" : e.designation(),
                        e.company() == null ? "Company" : e.company(),
                        null,
                        null,
                        null,
                        null,
                        e.endDate() != null && e.endDate().toLowerCase().contains("present"),
                        e.description()))
                .toList();
        List<EducationRequest> educations = resume.getEducation().stream()
                .map(ed -> new EducationRequest(
                        null,
                        ed.institution() == null ? "Institution" : ed.institution(),
                        ed.degree(),
                        ed.field(),
                        null,
                        null,
                        null,
                        null))
                .toList();
        List<CertificationRequest> certs = resume.getCertifications().stream()
                .map(c -> new CertificationRequest(null, c, null, null, null, null, null))
                .toList();
        List<ProjectRequest> projects = resume.getProjects().stream()
                .map(p -> new ProjectRequest(null, p.name(), p.description(), null, null, p.technologies(), null, null))
                .toList();
        List<LanguageRequest> languages = resume.getLanguages().stream()
                .map(l -> new LanguageRequest(null, l, null))
                .toList();
        List<SocialLinkRequest> socials = new ArrayList<>();
        if (resume.getLinkedIn() != null) {
            socials.add(new SocialLinkRequest(null, SocialPlatform.LINKEDIN, resume.getLinkedIn(), "LinkedIn"));
        }
        if (resume.getGithub() != null) {
            socials.add(new SocialLinkRequest(null, SocialPlatform.GITHUB, resume.getGithub(), "GitHub"));
        }
        if (resume.getPortfolio() != null) {
            socials.add(new SocialLinkRequest(null, SocialPlatform.PORTFOLIO, resume.getPortfolio(), "Portfolio"));
        }

        ResumeMetadataRequest meta = new ResumeMetadataRequest(
                null,
                null,
                null,
                "document:" + documentId,
                null,
                null,
                null,
                null,
                null,
                "Synced from resume parse of document " + documentId);

        var existing = profileRepository.findByUserAndTenant(principal.getUserId(), principal.getTenantId());
        if (existing.isPresent()) {
            UpdateProfileRequest update = new UpdateProfileRequest(
                    displayName,
                    headline(resume),
                    resume.getSummary(),
                    resume.getEmail(),
                    resume.getPhone(),
                    resume.getLocation(),
                    null,
                    null,
                    null,
                    true,
                    null,
                    skills.isEmpty() ? null : skills,
                    experiences.isEmpty() ? null : experiences,
                    educations.isEmpty() ? null : educations,
                    certs.isEmpty() ? null : certs,
                    projects.isEmpty() ? null : projects,
                    languages.isEmpty() ? null : languages,
                    socials.isEmpty() ? null : socials,
                    meta);
            var response = profileService.update(principal, existing.get().getId(), update);
            return Optional.of(response.id());
        }

        CreateProfileRequest create = new CreateProfileRequest(
                displayName,
                headline(resume),
                resume.getSummary(),
                resume.getEmail(),
                resume.getPhone(),
                resume.getLocation(),
                null,
                null,
                null,
                true,
                skills.isEmpty() ? null : skills,
                experiences.isEmpty() ? null : experiences,
                educations.isEmpty() ? null : educations,
                certs.isEmpty() ? null : certs,
                projects.isEmpty() ? null : projects,
                languages.isEmpty() ? null : languages,
                socials.isEmpty() ? null : socials,
                meta);
        var response = profileService.create(principal, create);
        return Optional.of(response.id());
    }

    private static String headline(CandidateResumeModel resume) {
        if (!resume.getExperience().isEmpty() && resume.getExperience().getFirst().designation() != null) {
            return resume.getExperience().getFirst().designation();
        }
        return null;
    }

    private static String skillCategory(CandidateResumeModel resume, String skill) {
        if (resume.getSoftSkills().contains(skill)) {
            return "soft";
        }
        if (resume.getTechnicalSkills().contains(skill)) {
            return "technical";
        }
        return "general";
    }
}
