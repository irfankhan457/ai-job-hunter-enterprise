package com.aijobhunter.interviewintelligence.application.port;

import java.util.List;
import java.util.UUID;

/** Local anti-corruption snapshot of a candidate profile. */
public record ProfileSnapshot(
        UUID id,
        String displayName,
        String headline,
        String seniority,
        Integer yearsExperience,
        List<String> skillNames) {
}
