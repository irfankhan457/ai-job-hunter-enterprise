package com.aijobhunter.common.port;

import java.util.List;
import java.util.UUID;

/**
 * Read model for candidate profiles consumed by matching, applications, and AI.
 * Keeps outer modules from depending on profile persistence internals.
 */
public interface ProfileQueryPort {

    ProfileSnapshot requireMine(UUID tenantId, UUID userId);

    ProfileSnapshot requireById(UUID tenantId, UUID profileId);

    record ProfileSnapshot(
            UUID id,
            UUID tenantId,
            UUID userId,
            String headline,
            String summary,
            String location,
            String remotePreference,
            String seniority,
            Integer desiredSalaryMin,
            Integer desiredSalaryMax,
            String salaryCurrency,
            String resumeText,
            List<String> skillNames
    ) {
        public String toContextText() {
            return """
                    Headline: %s
                    Seniority: %s
                    Location: %s
                    Remote: %s
                    Skills: %s
                    Summary: %s
                    Resume:
                    %s
                    """.formatted(
                    nullToEmpty(headline),
                    nullToEmpty(seniority),
                    nullToEmpty(location),
                    nullToEmpty(remotePreference),
                    skillNames == null ? "" : String.join(", ", skillNames),
                    nullToEmpty(summary),
                    nullToEmpty(resumeText));
        }

        private static String nullToEmpty(String value) {
            return value == null ? "" : value;
        }
    }
}
