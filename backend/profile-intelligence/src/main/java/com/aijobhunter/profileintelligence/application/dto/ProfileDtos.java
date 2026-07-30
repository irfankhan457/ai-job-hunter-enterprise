package com.aijobhunter.profileintelligence.application.dto;

import com.aijobhunter.profileintelligence.domain.model.EmploymentType;
import com.aijobhunter.profileintelligence.domain.model.LanguageProficiency;
import com.aijobhunter.profileintelligence.domain.model.SeniorityLevel;
import com.aijobhunter.profileintelligence.domain.model.SkillProficiency;
import com.aijobhunter.profileintelligence.domain.model.SocialPlatform;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public final class ProfileDtos {

    private ProfileDtos() {
    }

    public record CreateProfileRequest(
            @NotBlank @Size(max = 200) String displayName,
            @Size(max = 300) String headline,
            @Size(max = 10000) String summary,
            @Email @Size(max = 320) String email,
            @Size(max = 40) String phone,
            @Size(max = 200) String location,
            @Size(max = 8) String countryCode,
            SeniorityLevel seniority,
            @Min(0) @Max(80) Integer yearsExperience,
            Boolean openToWork,
            @Valid List<SkillRequest> skills,
            @Valid List<ExperienceRequest> experiences,
            @Valid List<EducationRequest> educations,
            @Valid List<CertificationRequest> certifications,
            @Valid List<ProjectRequest> projects,
            @Valid List<LanguageRequest> languages,
            @Valid List<SocialLinkRequest> socialLinks,
            @Valid ResumeMetadataRequest resumeMetadata) {
    }

    public record UpdateProfileRequest(
            @NotBlank @Size(max = 200) String displayName,
            @Size(max = 300) String headline,
            @Size(max = 10000) String summary,
            @Email @Size(max = 320) String email,
            @Size(max = 40) String phone,
            @Size(max = 200) String location,
            @Size(max = 8) String countryCode,
            SeniorityLevel seniority,
            @Min(0) @Max(80) Integer yearsExperience,
            Boolean openToWork,
            /** Expected optimistic lock version (rowVersion). Optional; when set, must match. */
            Long expectedRowVersion,
            @Valid List<SkillRequest> skills,
            @Valid List<ExperienceRequest> experiences,
            @Valid List<EducationRequest> educations,
            @Valid List<CertificationRequest> certifications,
            @Valid List<ProjectRequest> projects,
            @Valid List<LanguageRequest> languages,
            @Valid List<SocialLinkRequest> socialLinks,
            @Valid ResumeMetadataRequest resumeMetadata) {
    }

    public record SkillRequest(
            UUID id,
            @NotBlank @Size(max = 120) String name,
            @Size(max = 80) String category,
            SkillProficiency proficiency,
            @Min(0) @Max(50) Integer yearsUsed) {
    }

    public record ExperienceRequest(
            UUID id,
            @NotBlank @Size(max = 200) String title,
            @NotBlank @Size(max = 200) String company,
            @Size(max = 200) String location,
            EmploymentType employmentType,
            LocalDate startDate,
            LocalDate endDate,
            Boolean current,
            @Size(max = 10000) String description) {
    }

    public record EducationRequest(
            UUID id,
            @NotBlank @Size(max = 200) String institution,
            @Size(max = 200) String degree,
            @Size(max = 200) String fieldOfStudy,
            LocalDate startDate,
            LocalDate endDate,
            @Size(max = 64) String grade,
            @Size(max = 5000) String description) {
    }

    public record CertificationRequest(
            UUID id,
            @NotBlank @Size(max = 200) String name,
            @Size(max = 200) String authority,
            @Size(max = 120) String credentialId,
            @Size(max = 1000) String credentialUrl,
            LocalDate issuedOn,
            LocalDate expiresOn) {
    }

    public record ProjectRequest(
            UUID id,
            @NotBlank @Size(max = 200) String name,
            @Size(max = 10000) String description,
            @Size(max = 120) String role,
            @Size(max = 1000) String url,
            @Size(max = 2000) String technologies,
            LocalDate startDate,
            LocalDate endDate) {
    }

    public record LanguageRequest(
            UUID id,
            @NotBlank @Size(max = 80) String name,
            LanguageProficiency proficiency) {
    }

    public record SocialLinkRequest(
            UUID id,
            @NotNull SocialPlatform platform,
            @NotBlank @Size(max = 1000) String url,
            @Size(max = 120) String label) {
    }

    public record ResumeMetadataRequest(
            UUID id,
            @Size(max = 400) String originalFileName,
            @Size(max = 120) String contentType,
            @Size(max = 500) String storageKey,
            @Min(0) Long fileSizeBytes,
            @Size(max = 64) String checksumSha256,
            @Min(0) Integer pageCount,
            @Size(max = 16) String languageCode,
            Instant uploadedAt,
            @Size(max = 2000) String notes) {
    }

    public record ProfileResponse(
            UUID id,
            UUID tenantId,
            UUID userId,
            String displayName,
            String headline,
            String summary,
            String email,
            String phone,
            String location,
            String countryCode,
            SeniorityLevel seniority,
            Integer yearsExperience,
            boolean openToWork,
            int profileVersion,
            long rowVersion,
            Instant createdAt,
            Instant updatedAt,
            List<SkillResponse> skills,
            List<ExperienceResponse> experiences,
            List<EducationResponse> educations,
            List<CertificationResponse> certifications,
            List<ProjectResponse> projects,
            List<LanguageResponse> languages,
            List<SocialLinkResponse> socialLinks,
            ResumeMetadataResponse resumeMetadata) {
    }

    public record ProfileSummaryResponse(
            UUID id,
            String displayName,
            String headline,
            String location,
            SeniorityLevel seniority,
            Integer yearsExperience,
            boolean openToWork,
            int skillCount,
            int experienceCount,
            int educationCount,
            int profileVersion,
            Instant updatedAt) {
    }

    public record SkillResponse(
            UUID id, String name, String category, SkillProficiency proficiency, Integer yearsUsed) {
    }

    public record ExperienceResponse(
            UUID id,
            String title,
            String company,
            String location,
            EmploymentType employmentType,
            LocalDate startDate,
            LocalDate endDate,
            boolean current,
            String description) {
    }

    public record EducationResponse(
            UUID id,
            String institution,
            String degree,
            String fieldOfStudy,
            LocalDate startDate,
            LocalDate endDate,
            String grade,
            String description) {
    }

    public record CertificationResponse(
            UUID id,
            String name,
            String authority,
            String credentialId,
            String credentialUrl,
            LocalDate issuedOn,
            LocalDate expiresOn) {
    }

    public record ProjectResponse(
            UUID id,
            String name,
            String description,
            String role,
            String url,
            String technologies,
            LocalDate startDate,
            LocalDate endDate) {
    }

    public record LanguageResponse(UUID id, String name, LanguageProficiency proficiency) {
    }

    public record SocialLinkResponse(UUID id, SocialPlatform platform, String url, String label) {
    }

    public record ResumeMetadataResponse(
            UUID id,
            String originalFileName,
            String contentType,
            String storageKey,
            Long fileSizeBytes,
            String checksumSha256,
            Integer pageCount,
            String languageCode,
            Instant uploadedAt,
            String notes) {
    }
}
