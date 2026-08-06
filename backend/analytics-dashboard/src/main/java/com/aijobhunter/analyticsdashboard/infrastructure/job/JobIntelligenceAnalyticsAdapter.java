package com.aijobhunter.analyticsdashboard.infrastructure.job;

import com.aijobhunter.analyticsdashboard.application.port.JobAnalyticsPort;
import com.aijobhunter.jobintelligence.application.port.JobRepositoryPort;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component("analyticsDashboardJobAnalyticsAdapter")
public class JobIntelligenceAnalyticsAdapter implements JobAnalyticsPort {

    private final JobRepositoryPort jobRepositoryPort;

    public JobIntelligenceAnalyticsAdapter(JobRepositoryPort jobRepositoryPort) {
        this.jobRepositoryPort = jobRepositoryPort;
    }

    @Override
    public long countActiveJobs(UUID tenantId) {
        return jobRepositoryPort.listActiveJobs(tenantId).size();
    }

    @Override
    public long countMatchesForProfile(UUID tenantId, UUID profileId) {
        return jobRepositoryPort.listMatches(tenantId, profileId).size();
    }
}
