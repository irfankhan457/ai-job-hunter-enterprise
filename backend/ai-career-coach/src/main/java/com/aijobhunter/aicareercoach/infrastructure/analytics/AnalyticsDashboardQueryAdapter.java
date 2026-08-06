package com.aijobhunter.aicareercoach.infrastructure.analytics;

import com.aijobhunter.aicareercoach.application.port.acl.AnalyticsDashboardQueryPort;
import com.aijobhunter.aicareercoach.application.port.acl.AnalyticsDashboardSnapshot;
import com.aijobhunter.analyticsdashboard.application.service.AnalyticsDashboardApplicationService;
import com.aijobhunter.common.security.UserPrincipal;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component("aiCareerCoachAnalyticsDashboardQueryAdapter")
public class AnalyticsDashboardQueryAdapter implements AnalyticsDashboardQueryPort {

    private final AnalyticsDashboardApplicationService analyticsService;

    public AnalyticsDashboardQueryAdapter(AnalyticsDashboardApplicationService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @Override
    public Optional<AnalyticsDashboardSnapshot> loadProductivitySignals(UserPrincipal principal) {
        try {
            var productivity = analyticsService.productivity(principal);
            var success = analyticsService.successRates(principal);
            return Optional.of(new AnalyticsDashboardSnapshot(
                    productivity.activePipeline(),
                    success.successRate(),
                    success.offerRatio(),
                    productivity.productivityScore()));
        } catch (Exception ex) {
            return Optional.empty();
        }
    }
}
