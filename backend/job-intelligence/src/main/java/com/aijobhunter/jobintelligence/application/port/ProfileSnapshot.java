package com.aijobhunter.jobintelligence.application.port;

import java.util.List;
import java.util.UUID;

/**
 * Local anti-corruption snapshot of a candidate profile for job matching.
 */
public record ProfileSnapshot(
        UUID id,
        String displayName,
        String headline,
        String summary,
        String seniority,
        Integer yearsExperience,
        List<String> skillNames) {
}
