package com.aijobhunter.analyticsdashboard.infrastructure.recruiter;

import com.aijobhunter.analyticsdashboard.application.port.RecruiterAnalyticsPort;
import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.recruiterintelligence.application.service.RecruiterIntelligenceApplicationService;
import java.util.List;
import org.springframework.stereotype.Component;

@Component("analyticsDashboardRecruiterAnalyticsAdapter")
public class RecruiterIntelligenceAnalyticsAdapter implements RecruiterAnalyticsPort {

    private final RecruiterIntelligenceApplicationService recruiterService;

    public RecruiterIntelligenceAnalyticsAdapter(RecruiterIntelligenceApplicationService recruiterService) {
        this.recruiterService = recruiterService;
    }

    @Override
    public RecruiterMetrics metrics(UserPrincipal principal) {
        var a = recruiterService.analytics(principal);
        return new RecruiterMetrics(
                a.totalRecruiters(),
                a.activeRecruiters(),
                a.favorites(),
                a.openFollowUps(),
                a.averageRelationshipScore(),
                a.totalCommunicationsSampled());
    }

    @Override
    public List<RecruiterSummary> listRecruiters(UserPrincipal principal) {
        return recruiterService.list(principal, null).stream()
                .map(r -> {
                    boolean hasAi = false;
                    try {
                        var full = recruiterService.get(principal, r.id());
                        hasAi = full.aiSummary() != null && !full.aiSummary().isBlank();
                    } catch (Exception ignored) {
                        // ignore
                    }
                    return new RecruiterSummary(
                            r.id(),
                            r.fullName(),
                            r.status() == null ? null : r.status().name(),
                            r.relationshipScore(),
                            hasAi,
                            r.updatedAt());
                })
                .toList();
    }
}
