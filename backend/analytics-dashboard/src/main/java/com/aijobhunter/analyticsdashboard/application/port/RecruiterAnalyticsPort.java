package com.aijobhunter.analyticsdashboard.application.port;

import com.aijobhunter.common.security.UserPrincipal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface RecruiterAnalyticsPort {

    record RecruiterMetrics(
            long totalRecruiters,
            long activeRecruiters,
            long favorites,
            long openFollowUps,
            double averageRelationshipScore,
            long totalCommunications) {
    }

    record RecruiterSummary(
            UUID id, String fullName, String status, double relationshipScore, boolean hasAiSummary, Instant updatedAt) {
    }

    RecruiterMetrics metrics(UserPrincipal principal);

    List<RecruiterSummary> listRecruiters(UserPrincipal principal);
}
