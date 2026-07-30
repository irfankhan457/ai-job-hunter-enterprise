package com.aijobhunter.matching.domain;

public record MatchScoreBreakdown(
        double skillsScore,
        double titleScore,
        double locationScore,
        double seniorityScore,
        double salaryScore,
        double total
) {
    public String toReadable() {
        return "skills=%.1f,title=%.1f,location=%.1f,seniority=%.1f,salary=%.1f,total=%.1f"
                .formatted(skillsScore, titleScore, locationScore, seniorityScore, salaryScore, total);
    }
}
