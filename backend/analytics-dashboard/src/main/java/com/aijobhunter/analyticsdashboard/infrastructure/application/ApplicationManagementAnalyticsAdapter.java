package com.aijobhunter.analyticsdashboard.infrastructure.application;

import com.aijobhunter.analyticsdashboard.application.port.ApplicationAnalyticsPort;
import com.aijobhunter.analyticsdashboard.application.port.ApplicationSnapshot;
import com.aijobhunter.applicationmanagement.application.port.ApplicationRepositoryPort;
import com.aijobhunter.applicationmanagement.application.service.ApplicationManagementApplicationService;
import com.aijobhunter.applicationmanagement.domain.model.JobApplicationAggregate;
import com.aijobhunter.common.security.UserPrincipal;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

/**
 * Anti-corruption adapter: Application Management → local application analytics snapshots.
 */
@Component("analyticsDashboardApplicationAnalyticsAdapter")
public class ApplicationManagementAnalyticsAdapter implements ApplicationAnalyticsPort {

    private final ApplicationManagementApplicationService applicationService;
    private final ApplicationRepositoryPort applicationRepositoryPort;

    public ApplicationManagementAnalyticsAdapter(
            ApplicationManagementApplicationService applicationService,
            ApplicationRepositoryPort applicationRepositoryPort) {
        this.applicationService = applicationService;
        this.applicationRepositoryPort = applicationRepositoryPort;
    }

    @Override
    public ApplicationDashboardSnapshot loadDashboard(UserPrincipal principal) {
        var d = applicationService.dashboard(principal);
        double conversionInterview = toDouble(d.metrics().get("conversionToInterview"));
        double conversionOffer = toDouble(d.metrics().get("conversionToOffer"));
        long activePipeline = toLong(d.metrics().get("activePipeline"));
        return new ApplicationDashboardSnapshot(
                d.totalApplications(),
                d.countsByStatus() == null ? Map.of() : d.countsByStatus(),
                d.openFollowUps(),
                d.upcomingInterviews(),
                d.offers(),
                d.rejections(),
                d.withdrawals(),
                conversionInterview,
                conversionOffer,
                activePipeline);
    }

    @Override
    public List<ApplicationSnapshot> listMyApplications(UserPrincipal principal) {
        List<JobApplicationAggregate> apps =
                applicationRepositoryPort.findByOwner(principal.getTenantId(), principal.getUserId());
        return apps.stream()
                .map(a -> new ApplicationSnapshot(
                        a.getId(),
                        a.getProfileId(),
                        a.getJobId(),
                        a.getStatus() == null ? null : a.getStatus().name(),
                        a.getResumeOptimizationId(),
                        a.getNextFollowUpAt(),
                        a.getNextInterviewAt(),
                        a.getUpdatedAt(),
                        a.getCreatedAt()))
                .toList();
    }

    private static double toDouble(Object v) {
        if (v instanceof Number n) {
            return n.doubleValue();
        }
        return 0;
    }

    private static long toLong(Object v) {
        if (v instanceof Number n) {
            return n.longValue();
        }
        return 0;
    }
}
