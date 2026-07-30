package com.aijobhunter.resumeoptimizer.application.port;

import java.util.List;
import java.util.UUID;

/**
 * Local anti-corruption snapshot of a job for resume optimization.
 */
public record JobSnapshot(
        UUID id,
        String title,
        String company,
        String description,
        String normalizedTitle,
        List<String> skills) {
}
