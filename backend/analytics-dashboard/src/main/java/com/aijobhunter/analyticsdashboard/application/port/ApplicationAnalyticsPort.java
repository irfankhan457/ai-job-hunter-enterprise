package com.aijobhunter.analyticsdashboard.application.port;

import com.aijobhunter.common.security.UserPrincipal;
import java.util.List;
import java.util.Map;

public interface ApplicationAnalyticsPort {

    record ApplicationDashboardSnapshot(
            long totalApplications,
            Map<String, Long> countsByStatus,
            long openFollowUps,
            long upcomingInterviews,
            long offers,
            long rejections,
            long withdrawals,
            double conversionToInterview,
            double conversionToOffer,
            long activePipeline) {
    }

    ApplicationDashboardSnapshot loadDashboard(UserPrincipal principal);

    List<ApplicationSnapshot> listMyApplications(UserPrincipal principal);
}
