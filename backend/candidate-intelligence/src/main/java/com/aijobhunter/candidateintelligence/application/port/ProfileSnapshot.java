package com.aijobhunter.candidateintelligence.application.port;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Local anti-corruption snapshot of a candidate profile for this BC.
 * Does not expose foreign Profile Intelligence DTOs/entities on the port surface.
 */
public record ProfileSnapshot(
        UUID id,
        String displayName,
        String headline,
        String summary,
        String email,
        String seniority,
        Integer yearsExperience,
        List<SkillSnapshot> skills,
        List<ExperienceSnapshot> experiences,
        List<EducationSnapshot> educations,
        List<ProjectSnapshot> projects,
        int socialLinkCount) {

    public record SkillSnapshot(String name) {
    }

    public record ExperienceSnapshot(
            String title,
            String company,
            LocalDate startDate,
            LocalDate endDate,
            boolean current,
            String description) {
    }

    public record EducationSnapshot(
            String institution, String degree, String fieldOfStudy, LocalDate startDate, LocalDate endDate) {
    }

    public record ProjectSnapshot(String name, String description, String technologies) {
    }
}
