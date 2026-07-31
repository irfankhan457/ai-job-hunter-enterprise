package com.aijobhunter.interviewintelligence.infrastructure.jobs;

import com.aijobhunter.interviewintelligence.application.service.InterviewIntelligenceMaintenanceService;
import com.aijobhunter.interviewintelligence.config.InterviewIntelligenceProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Scheduled maintenance for Interview Intelligence.
 * Disabled when {@code app.interview-intelligence.jobs.enabled=false}.
 */
@Component
@ConditionalOnProperty(
        prefix = "app.interview-intelligence.jobs",
        name = "enabled",
        havingValue = "true",
        matchIfMissing = true)
public class InterviewIntelligenceScheduledJobs {

    private static final Logger log = LoggerFactory.getLogger(InterviewIntelligenceScheduledJobs.class);

    private final InterviewIntelligenceMaintenanceService maintenance;
    private final InterviewIntelligenceProperties properties;

    public InterviewIntelligenceScheduledJobs(
            InterviewIntelligenceMaintenanceService maintenance, InterviewIntelligenceProperties properties) {
        this.maintenance = maintenance;
        this.properties = properties;
    }

    /** Every 30 minutes: expire stale open mock sessions. */
    @Scheduled(fixedDelayString = "${app.interview-intelligence.jobs.mock-expiry-delay-ms:1800000}")
    public void expireMockSessions() {
        if (!properties.getJobs().isEnabled()) {
            return;
        }
        try {
            maintenance.expireStaleMockSessions();
        } catch (RuntimeException e) {
            log.error("Mock expiry job failed: {}", e.getMessage());
        }
    }

    /** Every 2 hours: readiness refresh for active prep workspaces. */
    @Scheduled(fixedDelayString = "${app.interview-intelligence.jobs.readiness-refresh-delay-ms:7200000}")
    public void refreshReadiness() {
        if (!properties.getJobs().isEnabled()) {
            return;
        }
        try {
            maintenance.refreshActiveReadiness();
        } catch (RuntimeException e) {
            log.error("Readiness refresh job failed: {}", e.getMessage());
        }
    }

    /** Every 6 hours: learning plan refresh for stale plans. */
    @Scheduled(fixedDelayString = "${app.interview-intelligence.jobs.learning-refresh-delay-ms:21600000}")
    public void refreshLearningPlans() {
        if (!properties.getJobs().isEnabled()) {
            return;
        }
        try {
            maintenance.refreshStaleLearningPlans();
        } catch (RuntimeException e) {
            log.error("Learning plan refresh job failed: {}", e.getMessage());
        }
    }
}
