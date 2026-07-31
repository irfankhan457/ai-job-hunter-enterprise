package com.aijobhunter.interviewintelligence.infrastructure.jobs;

import com.aijobhunter.interviewintelligence.application.port.SchedulerLockPort;
import com.aijobhunter.interviewintelligence.application.service.InterviewIntelligenceMaintenanceService;
import com.aijobhunter.interviewintelligence.config.InterviewIntelligenceProperties;
import java.time.Duration;
import java.util.function.IntSupplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Scheduled maintenance for Interview Intelligence.
 * Multi-instance safe: acquires a DB lease per job name before running.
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

    public static final String LOCK_MOCK_EXPIRY = "ii.mock_expiry";
    public static final String LOCK_READINESS = "ii.readiness_refresh";
    public static final String LOCK_LEARNING = "ii.learning_refresh";

    private final InterviewIntelligenceMaintenanceService maintenance;
    private final InterviewIntelligenceProperties properties;
    private final SchedulerLockPort schedulerLock;

    public InterviewIntelligenceScheduledJobs(
            InterviewIntelligenceMaintenanceService maintenance,
            InterviewIntelligenceProperties properties,
            SchedulerLockPort schedulerLock) {
        this.maintenance = maintenance;
        this.properties = properties;
        this.schedulerLock = schedulerLock;
    }

    /** Every 30 minutes: expire stale open mock sessions. */
    @Scheduled(fixedDelayString = "${app.interview-intelligence.jobs.mock-expiry-delay-ms:1800000}")
    public void expireMockSessions() {
        runWithLock(LOCK_MOCK_EXPIRY, Duration.ofMinutes(25), maintenance::expireStaleMockSessions);
    }

    /** Every 2 hours: readiness refresh for active prep workspaces (deterministic only). */
    @Scheduled(fixedDelayString = "${app.interview-intelligence.jobs.readiness-refresh-delay-ms:7200000}")
    public void refreshReadiness() {
        runWithLock(LOCK_READINESS, Duration.ofMinutes(90), maintenance::refreshActiveReadiness);
    }

    /** Every 6 hours: learning plan refresh for stale plans (deterministic only). */
    @Scheduled(fixedDelayString = "${app.interview-intelligence.jobs.learning-refresh-delay-ms:21600000}")
    public void refreshLearningPlans() {
        runWithLock(LOCK_LEARNING, Duration.ofHours(5), maintenance::refreshStaleLearningPlans);
    }

    private void runWithLock(String lockName, Duration lease, IntSupplier work) {
        if (!properties.getJobs().isEnabled()) {
            return;
        }
        if (!schedulerLock.tryAcquire(lockName, lease)) {
            log.debug("Skipping job {}; lock not acquired", lockName);
            return;
        }
        try {
            int processed = work.getAsInt();
            log.info("Job {} completed processed={}", lockName, processed);
        } catch (RuntimeException e) {
            log.error("Job {} failed: {}", lockName, e.getMessage());
        } finally {
            try {
                schedulerLock.release(lockName);
            } catch (RuntimeException e) {
                log.warn("Failed to release lock {}: {}", lockName, e.getMessage());
            }
        }
    }
}
