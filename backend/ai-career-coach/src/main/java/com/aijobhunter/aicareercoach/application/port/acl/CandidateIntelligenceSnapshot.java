package com.aijobhunter.aicareercoach.application.port.acl;

import java.util.List;
import java.util.UUID;

/** Local ACL snapshot — Candidate Intelligence. */
public record CandidateIntelligenceSnapshot(
        UUID analysisId,
        UUID profileId,
        String primaryRole,
        String seniority,
        double careerStrengthScore,
        List<String> missingSkills,
        List<String> strengths) {
}
