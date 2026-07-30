package com.aijobhunter.applicationmanagement.infrastructure.persistence;

import com.aijobhunter.applicationmanagement.application.port.ApplicationRepositoryPort;
import com.aijobhunter.applicationmanagement.domain.model.ActivityEntry;
import com.aijobhunter.applicationmanagement.domain.model.AnalyticsEvent;
import com.aijobhunter.applicationmanagement.domain.model.ApplicationAuditEntry;
import com.aijobhunter.applicationmanagement.domain.model.ApplicationStatus;
import com.aijobhunter.applicationmanagement.domain.model.JobApplicationAggregate;
import com.aijobhunter.applicationmanagement.domain.model.TimelineEvent;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component("applicationManagementRepositoryAdapter")
public class ApplicationRepositoryAdapter implements ApplicationRepositoryPort {

    private final SpringDataApplicationRepository applications;
    private final SpringDataTimelineRepository timelines;
    private final SpringDataActivityRepository activities;
    private final SpringDataAuditRepository audits;
    private final SpringDataAnalyticsRepository analytics;

    public ApplicationRepositoryAdapter(
            SpringDataApplicationRepository applications,
            SpringDataTimelineRepository timelines,
            SpringDataActivityRepository activities,
            SpringDataAuditRepository audits,
            SpringDataAnalyticsRepository analytics) {
        this.applications = applications;
        this.timelines = timelines;
        this.activities = activities;
        this.audits = audits;
        this.analytics = analytics;
    }

    @Override
    public JobApplicationAggregate save(JobApplicationAggregate application) {
        return applications.save(application);
    }

    @Override
    public Optional<JobApplicationAggregate> findByIdAndTenant(UUID id, UUID tenantId) {
        return applications.findByIdAndTenantIdAndDeletedAtIsNull(id, tenantId);
    }

    @Override
    public Optional<JobApplicationAggregate> findByProfileAndJob(UUID tenantId, UUID profileId, UUID jobId) {
        return applications.findByTenantIdAndProfileIdAndJobIdAndDeletedAtIsNull(tenantId, profileId, jobId);
    }

    @Override
    public List<JobApplicationAggregate> findByProfile(UUID tenantId, UUID profileId) {
        return applications.findByTenantIdAndProfileIdAndDeletedAtIsNullOrderByUpdatedAtDesc(tenantId, profileId);
    }

    @Override
    public List<JobApplicationAggregate> findByOwner(UUID tenantId, UUID ownerUserId) {
        return applications.findByTenantIdAndOwnerUserIdAndDeletedAtIsNullOrderByUpdatedAtDesc(tenantId, ownerUserId);
    }

    @Override
    public List<JobApplicationAggregate> findByTenant(UUID tenantId) {
        return applications.findByTenantIdAndDeletedAtIsNullOrderByUpdatedAtDesc(tenantId);
    }

    @Override
    public Map<ApplicationStatus, Long> countByStatus(UUID tenantId, UUID ownerUserId) {
        Map<ApplicationStatus, Long> map = new EnumMap<>(ApplicationStatus.class);
        for (Object[] row : applications.countByStatusRaw(tenantId, ownerUserId)) {
            map.put((ApplicationStatus) row[0], (Long) row[1]);
        }
        return map;
    }

    @Override
    public void saveTimeline(TimelineEvent event) {
        timelines.save(event);
    }

    @Override
    public List<TimelineEvent> listTimeline(UUID applicationId) {
        return timelines.findByApplicationIdOrderByCreatedAtDesc(applicationId);
    }

    @Override
    public void saveActivity(ActivityEntry entry) {
        activities.save(entry);
    }

    @Override
    public List<ActivityEntry> listActivity(UUID applicationId) {
        return activities.findByApplicationIdOrderByCreatedAtDesc(applicationId);
    }

    @Override
    public void saveAudit(ApplicationAuditEntry entry) {
        audits.save(entry);
    }

    @Override
    public void saveAnalytics(AnalyticsEvent event) {
        analytics.save(event);
    }
}
