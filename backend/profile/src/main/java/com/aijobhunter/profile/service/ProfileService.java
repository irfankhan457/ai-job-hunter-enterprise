package com.aijobhunter.profile.service;

import com.aijobhunter.common.error.ApiException;
import com.aijobhunter.common.port.SkillExtractionPort;
import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.profile.domain.CandidateProfile;
import com.aijobhunter.profile.domain.Education;
import com.aijobhunter.profile.domain.ProfileSkill;
import com.aijobhunter.profile.domain.SkillProficiency;
import com.aijobhunter.profile.domain.WorkExperience;
import com.aijobhunter.profile.repo.CandidateProfileRepository;
import com.aijobhunter.profile.web.dto.ProfileDtos.EducationDto;
import com.aijobhunter.profile.web.dto.ProfileDtos.ExperienceDto;
import com.aijobhunter.profile.web.dto.ProfileDtos.SkillDto;
import com.aijobhunter.profile.web.dto.ProfileDtos.UpsertProfileRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Application service returns domain types; HTTP DTOs are mapped in the web adapter only.
 */
@Service
public class ProfileService {

    private final CandidateProfileRepository profileRepository;
    private final SkillExtractionPort skillExtractionPort;

    public ProfileService(
            CandidateProfileRepository profileRepository, SkillExtractionPort skillExtractionPort) {
        this.profileRepository = profileRepository;
        this.skillExtractionPort = skillExtractionPort;
    }

    @Transactional
    public CandidateProfile getOrCreateMine(UserPrincipal principal) {
        return profileRepository
                .findByUserIdAndTenantIdAndDeletedAtIsNull(principal.getUserId(), principal.getTenantId())
                .orElseGet(() -> {
                    CandidateProfile created = new CandidateProfile(
                            UUID.randomUUID(), principal.getTenantId(), principal.getUserId());
                    return profileRepository.save(created);
                });
    }

    @Transactional
    public CandidateProfile upsertMine(UserPrincipal principal, UpsertProfileRequest request) {
        CandidateProfile profile = profileRepository
                .findByUserIdAndTenantIdAndDeletedAtIsNull(principal.getUserId(), principal.getTenantId())
                .orElseGet(() -> new CandidateProfile(
                        UUID.randomUUID(), principal.getTenantId(), principal.getUserId()));

        profile.setHeadline(trimToNull(request.headline()));
        profile.setSummary(trimToNull(request.summary()));
        profile.setLocation(trimToNull(request.location()));
        profile.setRemotePreference(request.remotePreference());
        profile.setSeniority(request.seniority());
        profile.setDesiredSalaryMin(request.desiredSalaryMin());
        profile.setDesiredSalaryMax(request.desiredSalaryMax());
        if (request.salaryCurrency() != null && !request.salaryCurrency().isBlank()) {
            profile.setSalaryCurrency(request.salaryCurrency().trim().toUpperCase());
        }
        profile.setResumeText(trimToNull(request.resumeText()));

        if (request.skills() != null) {
            List<ProfileSkill> skills = new ArrayList<>();
            int order = 0;
            for (SkillDto dto : request.skills()) {
                skills.add(new ProfileSkill(
                        dto.id() != null ? dto.id() : UUID.randomUUID(),
                        dto.name().trim(),
                        dto.proficiency() != null ? dto.proficiency() : SkillProficiency.INTERMEDIATE,
                        order++));
            }
            profile.replaceSkills(skills);
        }

        if (request.experiences() != null) {
            List<WorkExperience> experiences = new ArrayList<>();
            int order = 0;
            for (ExperienceDto dto : request.experiences()) {
                experiences.add(new WorkExperience(
                        dto.id() != null ? dto.id() : UUID.randomUUID(),
                        dto.title().trim(),
                        dto.company().trim(),
                        trimToNull(dto.location()),
                        dto.startDate(),
                        dto.endDate(),
                        dto.current(),
                        trimToNull(dto.description()),
                        order++));
            }
            profile.replaceExperiences(experiences);
        }

        if (request.educations() != null) {
            List<Education> educations = new ArrayList<>();
            int order = 0;
            for (EducationDto dto : request.educations()) {
                educations.add(new Education(
                        dto.id() != null ? dto.id() : UUID.randomUUID(),
                        dto.institution().trim(),
                        trimToNull(dto.degree()),
                        trimToNull(dto.fieldOfStudy()),
                        dto.startDate(),
                        dto.endDate(),
                        order++));
            }
            profile.replaceEducations(educations);
        }

        return profileRepository.save(profile);
    }

    @Transactional(readOnly = true)
    public CandidateProfile requireMine(UserPrincipal principal) {
        return profileRepository
                .findByUserIdAndTenantIdAndDeletedAtIsNull(principal.getUserId(), principal.getTenantId())
                .orElseThrow(() -> ApiException.notFound("Profile not found. Create your profile first."));
    }

    @Transactional(readOnly = true)
    public CandidateProfile requireById(UUID profileId, UUID tenantId) {
        return profileRepository
                .findByIdAndTenantIdAndDeletedAtIsNull(profileId, tenantId)
                .orElseThrow(() -> ApiException.notFound("Profile not found"));
    }

    @Transactional
    public List<String> extractSkills(UserPrincipal principal, String text) {
        return skillExtractionPort.extractSkills(principal.getTenantId(), text);
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
