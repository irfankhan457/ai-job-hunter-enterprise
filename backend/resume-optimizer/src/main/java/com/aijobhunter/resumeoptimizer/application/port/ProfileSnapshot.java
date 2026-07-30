package com.aijobhunter.resumeoptimizer.application.port;

import java.util.List;
import java.util.UUID;

/**
 * Local anti-corruption snapshot of a candidate profile for resume optimization.
 */
public record ProfileSnapshot(
        UUID id,
        String displayName,
        String headline,
        String summary,
        String email,
        String phone,
        String location,
        List<SkillSnapshot> skills,
        List<ExperienceSnapshot> experiences,
        List<ProjectSnapshot> projects) {

    public record SkillSnapshot(String name) {
    }

    public record ExperienceSnapshot(String title, String company, String description) {
    }

    public record ProjectSnapshot(String name, String description) {
    }
}
