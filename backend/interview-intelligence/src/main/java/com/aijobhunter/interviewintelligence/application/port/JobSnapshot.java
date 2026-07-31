package com.aijobhunter.interviewintelligence.application.port;

import java.util.List;
import java.util.UUID;

/** Local anti-corruption snapshot of a job posting. */
public record JobSnapshot(
        UUID id,
        String title,
        String company,
        String location,
        String description,
        String seniority,
        List<String> skillNames) {
}
