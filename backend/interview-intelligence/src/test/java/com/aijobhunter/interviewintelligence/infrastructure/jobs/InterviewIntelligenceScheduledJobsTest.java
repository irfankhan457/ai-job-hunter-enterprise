package com.aijobhunter.interviewintelligence.infrastructure.jobs;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.aijobhunter.interviewintelligence.application.port.SchedulerLockPort;
import com.aijobhunter.interviewintelligence.application.service.InterviewIntelligenceMaintenanceService;
import com.aijobhunter.interviewintelligence.config.InterviewIntelligenceProperties;
import java.time.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class InterviewIntelligenceScheduledJobsTest {

    @Mock
    InterviewIntelligenceMaintenanceService maintenance;
    @Mock
    SchedulerLockPort schedulerLock;

    InterviewIntelligenceProperties properties;
    InterviewIntelligenceScheduledJobs jobs;

    @BeforeEach
    void setUp() {
        properties = new InterviewIntelligenceProperties();
        properties.getJobs().setEnabled(true);
        jobs = new InterviewIntelligenceScheduledJobs(maintenance, properties, schedulerLock);
    }

    @Test
    void skipsWorkWhenLockNotAcquired() {
        when(schedulerLock.tryAcquire(eq(InterviewIntelligenceScheduledJobs.LOCK_MOCK_EXPIRY), any(Duration.class)))
                .thenReturn(false);

        jobs.expireMockSessions();

        verify(maintenance, never()).expireStaleMockSessions();
        verify(schedulerLock, never()).release(any());
    }

    @Test
    void runsAndReleasesWhenLockAcquired() {
        when(schedulerLock.tryAcquire(eq(InterviewIntelligenceScheduledJobs.LOCK_READINESS), any(Duration.class)))
                .thenReturn(true);
        when(maintenance.refreshActiveReadiness()).thenReturn(3);

        jobs.refreshReadiness();

        verify(maintenance).refreshActiveReadiness();
        verify(schedulerLock).release(InterviewIntelligenceScheduledJobs.LOCK_READINESS);
    }

    @Test
    void releasesLockEvenWhenWorkFails() {
        when(schedulerLock.tryAcquire(eq(InterviewIntelligenceScheduledJobs.LOCK_LEARNING), any(Duration.class)))
                .thenReturn(true);
        when(maintenance.refreshStaleLearningPlans()).thenThrow(new RuntimeException("boom"));

        jobs.refreshLearningPlans();

        verify(schedulerLock).release(InterviewIntelligenceScheduledJobs.LOCK_LEARNING);
    }
}
