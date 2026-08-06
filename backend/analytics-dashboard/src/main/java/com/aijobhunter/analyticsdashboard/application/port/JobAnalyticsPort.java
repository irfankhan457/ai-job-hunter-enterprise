package com.aijobhunter.analyticsdashboard.application.port;

import java.util.UUID;

public interface JobAnalyticsPort {

    long countActiveJobs(UUID tenantId);

    long countMatchesForProfile(UUID tenantId, UUID profileId);
}
