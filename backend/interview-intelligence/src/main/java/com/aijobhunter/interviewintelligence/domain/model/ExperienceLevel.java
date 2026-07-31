package com.aijobhunter.interviewintelligence.domain.model;

import java.util.Locale;

/**
 * Experience band used by the deterministic catalog (independent of profile seniority enums).
 */
public enum ExperienceLevel {
    JUNIOR,
    MID,
    SENIOR,
    STAFF;

    public static ExperienceLevel fromSeniorityOrYears(String seniority, Integer yearsExperience) {
        if (seniority != null && !seniority.isBlank()) {
            String s = seniority.trim().toUpperCase(Locale.ROOT);
            if (s.contains("INTERN") || s.contains("JUNIOR") || s.contains("ENTRY")) {
                return JUNIOR;
            }
            if (s.contains("STAFF") || s.contains("PRINCIPAL") || s.contains("LEAD") || s.contains("ARCHITECT")) {
                return STAFF;
            }
            if (s.contains("SENIOR") || s.contains("SR")) {
                return SENIOR;
            }
            if (s.contains("MID") || s.contains("INTERMEDIATE")) {
                return MID;
            }
        }
        if (yearsExperience != null) {
            if (yearsExperience < 2) {
                return JUNIOR;
            }
            if (yearsExperience < 5) {
                return MID;
            }
            if (yearsExperience < 10) {
                return SENIOR;
            }
            return STAFF;
        }
        return MID;
    }
}
