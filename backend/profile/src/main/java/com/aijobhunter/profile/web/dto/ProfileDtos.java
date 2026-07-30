package com.aijobhunter.profile.web.dto;

import com.aijobhunter.profile.domain.CandidateProfile;
import com.aijobhunter.profile.domain.Education;
import com.aijobhunter.profile.domain.ProfileSkill;
import com.aijobhunter.profile.domain.RemotePreference;
import com.aijobhunter.profile.domain.SeniorityLevel;
import com.aijobhunter.profile.domain.SkillProficiency;
import com.aijobhunter.profile.domain.WorkExperience;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public final class ProfileDtos {

    private ProfileDtos() {
    }

    public record SkillDto(
            UUID id,
            @NotBlank @Size(max = 120) String name,
            @NotNull SkillProficiency proficiency
    ) {
    }

    public record ExperienceDto(
            UUID id,
            @NotBlank @Size(max = 200) String title,
            @NotBlank @Size(max = 200) String company,
            @Size(max = 200) String location,
            LocalDate startDate,
            LocalDate endDate,
            boolean current,
            String description
    ) {
    }

    public record EducationDto(
            UUID id,
            @NotBlank @Size(max = 200) String institution,
            @Size(max = 200) String degree,
            @Size(max = 200) String fieldOfStudy,
            LocalDate startDate,
            LocalDate endDate
    ) {
    }

    public record ProfileResponse(
            UUID id,
            UUID userId,
            String headline,
            String summary,
            String location,
            RemotePreference remotePreference,
            SeniorityLevel seniority,
            Integer desiredSalaryMin,
            Integer desiredSalaryMax,
            String salaryCurrency,
            String resumeText,
            List<SkillDto> skills,
            List<ExperienceDto> experiences,
            List<EducationDto> educations
    ) {
        public static ProfileResponse from(CandidateProfile profile) {
            return new ProfileResponse(
                    profile.getId(),
                    profile.getUserId(),
                    profile.getHeadline(),
                    profile.getSummary(),
                    profile.getLocation(),
                    profile.getRemotePreference(),
                    profile.getSeniority(),
                    profile.getDesiredSalaryMin(),
                    profile.getDesiredSalaryMax(),
                    profile.getSalaryCurrency(),
                    profile.getResumeText(),
                    profile.getSkills().stream()
                            .map(s -> new SkillDto(s.getId(), s.getName(), s.getProficiency()))
                            .toList(),
                    profile.getExperiences().stream()
                            .map(e -> new ExperienceDto(
                                    e.getId(),
                                    e.getTitle(),
                                    e.getCompany(),
                                    e.getLocation(),
                                    e.getStartDate(),
                                    e.getEndDate(),
                                    e.isCurrent(),
                                    e.getDescription()))
                            .toList(),
                    profile.getEducations().stream()
                            .map(e -> new EducationDto(
                                    e.getId(),
                                    e.getInstitution(),
                                    e.getDegree(),
                                    e.getFieldOfStudy(),
                                    e.getStartDate(),
                                    e.getEndDate()))
                            .toList());
        }
    }

    public record UpsertProfileRequest(
            @Size(max = 300) String headline,
            String summary,
            @Size(max = 200) String location,
            @NotNull RemotePreference remotePreference,
            @NotNull SeniorityLevel seniority,
            Integer desiredSalaryMin,
            Integer desiredSalaryMax,
            @Size(max = 8) String salaryCurrency,
            String resumeText,
            List<@Valid SkillDto> skills,
            List<@Valid ExperienceDto> experiences,
            List<@Valid EducationDto> educations
    ) {
    }

    public record ExtractSkillsRequest(@NotBlank @Size(max = 50000) String text) {
    }

    public record ExtractSkillsResponse(List<String> skills) {
    }
}
