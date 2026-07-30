package com.aijobhunter.profileintelligence.application.mapper;

import com.aijobhunter.profileintelligence.application.dto.ProfileDtos.CertificationRequest;
import com.aijobhunter.profileintelligence.application.dto.ProfileDtos.CertificationResponse;
import com.aijobhunter.profileintelligence.application.dto.ProfileDtos.CreateProfileRequest;
import com.aijobhunter.profileintelligence.application.dto.ProfileDtos.EducationRequest;
import com.aijobhunter.profileintelligence.application.dto.ProfileDtos.EducationResponse;
import com.aijobhunter.profileintelligence.application.dto.ProfileDtos.ExperienceRequest;
import com.aijobhunter.profileintelligence.application.dto.ProfileDtos.ExperienceResponse;
import com.aijobhunter.profileintelligence.application.dto.ProfileDtos.LanguageRequest;
import com.aijobhunter.profileintelligence.application.dto.ProfileDtos.LanguageResponse;
import com.aijobhunter.profileintelligence.application.dto.ProfileDtos.ProfileResponse;
import com.aijobhunter.profileintelligence.application.dto.ProfileDtos.ProfileSummaryResponse;
import com.aijobhunter.profileintelligence.application.dto.ProfileDtos.ProjectRequest;
import com.aijobhunter.profileintelligence.application.dto.ProfileDtos.ProjectResponse;
import com.aijobhunter.profileintelligence.application.dto.ProfileDtos.ResumeMetadataRequest;
import com.aijobhunter.profileintelligence.application.dto.ProfileDtos.ResumeMetadataResponse;
import com.aijobhunter.profileintelligence.application.dto.ProfileDtos.SkillRequest;
import com.aijobhunter.profileintelligence.application.dto.ProfileDtos.SkillResponse;
import com.aijobhunter.profileintelligence.application.dto.ProfileDtos.SocialLinkRequest;
import com.aijobhunter.profileintelligence.application.dto.ProfileDtos.SocialLinkResponse;
import com.aijobhunter.profileintelligence.application.dto.ProfileDtos.UpdateProfileRequest;
import com.aijobhunter.profileintelligence.domain.model.CandidateProfile;
import com.aijobhunter.profileintelligence.domain.model.Certification;
import com.aijobhunter.profileintelligence.domain.model.Education;
import com.aijobhunter.profileintelligence.domain.model.LanguageSkill;
import com.aijobhunter.profileintelligence.domain.model.ProfileSkill;
import com.aijobhunter.profileintelligence.domain.model.Project;
import com.aijobhunter.profileintelligence.domain.model.ResumeMetadata;
import com.aijobhunter.profileintelligence.domain.model.SeniorityLevel;
import com.aijobhunter.profileintelligence.domain.model.SkillProficiency;
import com.aijobhunter.profileintelligence.domain.model.SocialLink;
import com.aijobhunter.profileintelligence.domain.model.WorkExperience;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class ProfileMapper {

    public void applyCreate(CandidateProfile profile, CreateProfileRequest request) {
        profile.applyCore(
                trim(request.displayName()),
                trimToNull(request.headline()),
                trimToNull(request.summary()),
                trimToNull(request.email()),
                trimToNull(request.phone()),
                trimToNull(request.location()),
                trimToNull(request.countryCode()),
                request.seniority() == null ? SeniorityLevel.MID : request.seniority(),
                request.yearsExperience(),
                request.openToWork() == null || request.openToWork());
        applyCollections(
                profile,
                request.skills(),
                request.experiences(),
                request.educations(),
                request.certifications(),
                request.projects(),
                request.languages(),
                request.socialLinks(),
                request.resumeMetadata());
    }

    public void applyUpdate(CandidateProfile profile, UpdateProfileRequest request) {
        profile.applyCore(
                trim(request.displayName()),
                trimToNull(request.headline()),
                trimToNull(request.summary()),
                trimToNull(request.email()),
                trimToNull(request.phone()),
                trimToNull(request.location()),
                trimToNull(request.countryCode()),
                request.seniority() == null ? profile.getSeniority() : request.seniority(),
                request.yearsExperience(),
                request.openToWork() == null || request.openToWork());
        applyCollections(
                profile,
                request.skills(),
                request.experiences(),
                request.educations(),
                request.certifications(),
                request.projects(),
                request.languages(),
                request.socialLinks(),
                request.resumeMetadata());
    }

    private void applyCollections(
            CandidateProfile profile,
            List<SkillRequest> skills,
            List<ExperienceRequest> experiences,
            List<EducationRequest> educations,
            List<CertificationRequest> certifications,
            List<ProjectRequest> projects,
            List<LanguageRequest> languages,
            List<SocialLinkRequest> socialLinks,
            ResumeMetadataRequest resumeMetadata) {
        if (skills != null) {
            profile.replaceSkills(mapSkills(skills));
        }
        if (experiences != null) {
            profile.replaceExperiences(mapExperiences(experiences));
        }
        if (educations != null) {
            profile.replaceEducations(mapEducations(educations));
        }
        if (certifications != null) {
            profile.replaceCertifications(mapCertifications(certifications));
        }
        if (projects != null) {
            profile.replaceProjects(mapProjects(projects));
        }
        if (languages != null) {
            profile.replaceLanguages(mapLanguages(languages));
        }
        if (socialLinks != null) {
            profile.replaceSocialLinks(mapSocialLinks(socialLinks));
        }
        if (resumeMetadata != null) {
            profile.setResumeMetadata(mapResume(resumeMetadata));
        }
    }

    public ProfileResponse toResponse(CandidateProfile p) {
        return new ProfileResponse(
                p.getId(),
                p.getTenantId(),
                p.getUserId(),
                p.getDisplayName(),
                p.getHeadline(),
                p.getSummary(),
                p.getEmail(),
                p.getPhone(),
                p.getLocation(),
                p.getCountryCode(),
                p.getSeniority(),
                p.getYearsExperience(),
                p.isOpenToWork(),
                p.getProfileVersion(),
                p.getRowVersion(),
                p.getCreatedAt(),
                p.getUpdatedAt(),
                p.getSkills().stream()
                        .map(s -> new SkillResponse(
                                s.getId(), s.getName(), s.getCategory(), s.getProficiency(), s.getYearsUsed()))
                        .toList(),
                p.getExperiences().stream()
                        .map(e -> new ExperienceResponse(
                                e.getId(),
                                e.getTitle(),
                                e.getCompany(),
                                e.getLocation(),
                                e.getEmploymentType(),
                                e.getStartDate(),
                                e.getEndDate(),
                                e.isCurrent(),
                                e.getDescription()))
                        .toList(),
                p.getEducations().stream()
                        .map(e -> new EducationResponse(
                                e.getId(),
                                e.getInstitution(),
                                e.getDegree(),
                                e.getFieldOfStudy(),
                                e.getStartDate(),
                                e.getEndDate(),
                                e.getGrade(),
                                e.getDescription()))
                        .toList(),
                p.getCertifications().stream()
                        .map(c -> new CertificationResponse(
                                c.getId(),
                                c.getName(),
                                c.getAuthority(),
                                c.getCredentialId(),
                                c.getCredentialUrl(),
                                c.getIssuedOn(),
                                c.getExpiresOn()))
                        .toList(),
                p.getProjects().stream()
                        .map(pr -> new ProjectResponse(
                                pr.getId(),
                                pr.getName(),
                                pr.getDescription(),
                                pr.getRole(),
                                pr.getUrl(),
                                pr.getTechnologies(),
                                pr.getStartDate(),
                                pr.getEndDate()))
                        .toList(),
                p.getLanguages().stream()
                        .map(l -> new LanguageResponse(l.getId(), l.getName(), l.getProficiency()))
                        .toList(),
                p.getSocialLinks().stream()
                        .map(s -> new SocialLinkResponse(s.getId(), s.getPlatform(), s.getUrl(), s.getLabel()))
                        .toList(),
                p.getResumeMetadata() == null
                        ? null
                        : new ResumeMetadataResponse(
                                p.getResumeMetadata().getId(),
                                p.getResumeMetadata().getOriginalFileName(),
                                p.getResumeMetadata().getContentType(),
                                p.getResumeMetadata().getStorageKey(),
                                p.getResumeMetadata().getFileSizeBytes(),
                                p.getResumeMetadata().getChecksumSha256(),
                                p.getResumeMetadata().getPageCount(),
                                p.getResumeMetadata().getLanguageCode(),
                                p.getResumeMetadata().getUploadedAt(),
                                p.getResumeMetadata().getNotes()));
    }

    public ProfileSummaryResponse toSummary(CandidateProfile p) {
        return new ProfileSummaryResponse(
                p.getId(),
                p.getDisplayName(),
                p.getHeadline(),
                p.getLocation(),
                p.getSeniority(),
                p.getYearsExperience(),
                p.isOpenToWork(),
                p.getSkills().size(),
                p.getExperiences().size(),
                p.getEducations().size(),
                p.getProfileVersion(),
                p.getUpdatedAt());
    }

    private List<ProfileSkill> mapSkills(List<SkillRequest> items) {
        List<ProfileSkill> list = new ArrayList<>();
        int order = 0;
        for (SkillRequest r : items) {
            list.add(new ProfileSkill(
                    r.id(),
                    trim(r.name()),
                    trimToNull(r.category()),
                    r.proficiency() == null ? SkillProficiency.INTERMEDIATE : r.proficiency(),
                    r.yearsUsed(),
                    order++));
        }
        return list;
    }

    private List<WorkExperience> mapExperiences(List<ExperienceRequest> items) {
        List<WorkExperience> list = new ArrayList<>();
        int order = 0;
        for (ExperienceRequest r : items) {
            list.add(new WorkExperience(
                    r.id(),
                    trim(r.title()),
                    trim(r.company()),
                    trimToNull(r.location()),
                    r.employmentType(),
                    r.startDate(),
                    r.endDate(),
                    r.current() != null && r.current(),
                    trimToNull(r.description()),
                    order++));
        }
        return list;
    }

    private List<Education> mapEducations(List<EducationRequest> items) {
        List<Education> list = new ArrayList<>();
        int order = 0;
        for (EducationRequest r : items) {
            list.add(new Education(
                    r.id(),
                    trim(r.institution()),
                    trimToNull(r.degree()),
                    trimToNull(r.fieldOfStudy()),
                    r.startDate(),
                    r.endDate(),
                    trimToNull(r.grade()),
                    trimToNull(r.description()),
                    order++));
        }
        return list;
    }

    private List<Certification> mapCertifications(List<CertificationRequest> items) {
        List<Certification> list = new ArrayList<>();
        int order = 0;
        for (CertificationRequest r : items) {
            list.add(new Certification(
                    r.id(),
                    trim(r.name()),
                    trimToNull(r.authority()),
                    trimToNull(r.credentialId()),
                    trimToNull(r.credentialUrl()),
                    r.issuedOn(),
                    r.expiresOn(),
                    order++));
        }
        return list;
    }

    private List<Project> mapProjects(List<ProjectRequest> items) {
        List<Project> list = new ArrayList<>();
        int order = 0;
        for (ProjectRequest r : items) {
            list.add(new Project(
                    r.id(),
                    trim(r.name()),
                    trimToNull(r.description()),
                    trimToNull(r.role()),
                    trimToNull(r.url()),
                    trimToNull(r.technologies()),
                    r.startDate(),
                    r.endDate(),
                    order++));
        }
        return list;
    }

    private List<LanguageSkill> mapLanguages(List<LanguageRequest> items) {
        List<LanguageSkill> list = new ArrayList<>();
        int order = 0;
        for (LanguageRequest r : items) {
            list.add(new LanguageSkill(r.id(), trim(r.name()), r.proficiency(), order++));
        }
        return list;
    }

    private List<SocialLink> mapSocialLinks(List<SocialLinkRequest> items) {
        List<SocialLink> list = new ArrayList<>();
        int order = 0;
        for (SocialLinkRequest r : items) {
            list.add(new SocialLink(r.id(), r.platform(), trim(r.url()), trimToNull(r.label()), order++));
        }
        return list;
    }

    private ResumeMetadata mapResume(ResumeMetadataRequest r) {
        return new ResumeMetadata(
                r.id() == null ? UUID.randomUUID() : r.id(),
                trimToNull(r.originalFileName()),
                trimToNull(r.contentType()),
                trimToNull(r.storageKey()),
                r.fileSizeBytes(),
                trimToNull(r.checksumSha256()),
                r.pageCount(),
                trimToNull(r.languageCode()),
                r.uploadedAt(),
                trimToNull(r.notes()));
    }

    private static String trim(String value) {
        return value == null ? null : value.trim();
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String t = value.trim();
        return t.isEmpty() ? null : t;
    }
}
