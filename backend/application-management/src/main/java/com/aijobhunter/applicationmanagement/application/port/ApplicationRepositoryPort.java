package com.aijobhunter.applicationmanagement.application.port;

import com.aijobhunter.applicationmanagement.domain.model.ActivityEntry;
import com.aijobhunter.applicationmanagement.domain.model.AnalyticsEvent;
import com.aijobhunter.applicationmanagement.domain.model.ApplicationAuditEntry;
import com.aijobhunter.applicationmanagement.domain.model.ApplicationStatus;
import com.aijobhunter.applicationmanagement.domain.model.JobApplicationAggregate;
import com.aijobhunter.applicationmanagement.domain.model.TimelineEvent;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public interface ApplicationRepositoryPort {

    JobApplicationAggregate save(JobApplicationAggregate application);

    Optional<JobApplicationAggregate> findByIdAndTenant(UUID id, UUID tenantId);

    Optional<JobApplicationAggregate> findByProfileAndJob(UUID tenantId, UUID profileId, UUID jobId);

    List<JobApplicationAggregate> findByProfile(UUID tenantId, UUID profileId);

    List<JobApplicationAggregate> findByOwner(UUID tenantId, UUID ownerUserId);

    List<JobApplicationAggregate> findByTenant(UUID tenantId);

    Map<ApplicationStatus, Long> countByStatus(UUID tenantId, UUID ownerUserId);

    void saveTimeline(TimelineEvent event);

    List<TimelineEvent> listTimeline(UUID applicationId);

    void saveActivity(ActivityEntry entry);

    List<ActivityEntry> listActivity(UUID applicationId);

    void saveAudit(ApplicationAuditEntry entry);

    void saveAnalytics(AnalyticsEvent event);
}
