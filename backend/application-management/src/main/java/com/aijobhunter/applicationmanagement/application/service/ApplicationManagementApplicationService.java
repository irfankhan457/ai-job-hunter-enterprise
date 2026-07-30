package com.aijobhunter.applicationmanagement.application.service;

import com.aijobhunter.applicationmanagement.application.dto.ApplicationManagementDtos.ApplicationResponse;
import com.aijobhunter.applicationmanagement.application.dto.ApplicationManagementDtos.ApplicationSummaryResponse;
import com.aijobhunter.applicationmanagement.application.dto.ApplicationManagementDtos.CreateApplicationRequest;
import com.aijobhunter.applicationmanagement.application.dto.ApplicationManagementDtos.DashboardResponse;
import com.aijobhunter.applicationmanagement.application.dto.ApplicationManagementDtos.InterviewDto;
import com.aijobhunter.applicationmanagement.application.dto.ApplicationManagementDtos.StatusUpdateRequest;
import com.aijobhunter.applicationmanagement.application.mapper.ApplicationMapper;
import com.aijobhunter.applicationmanagement.application.port.ApplicationRepositoryPort;
import com.aijobhunter.applicationmanagement.application.port.JobQueryPort;
import com.aijobhunter.applicationmanagement.application.port.ProfileQueryPort;
import com.aijobhunter.applicationmanagement.application.port.ResumeOptimizationQueryPort;
import com.aijobhunter.applicationmanagement.application.workflow.ApplicationStatusWorkflow;
import com.aijobhunter.applicationmanagement.domain.model.ActivityEntry;
import com.aijobhunter.applicationmanagement.domain.model.AnalyticsEvent;
import com.aijobhunter.applicationmanagement.domain.model.ApplicationAuditEntry;
import com.aijobhunter.applicationmanagement.domain.model.ApplicationNote;
import com.aijobhunter.applicationmanagement.domain.model.ApplicationStatus;
import com.aijobhunter.applicationmanagement.domain.model.FollowUpReminder;
import com.aijobhunter.applicationmanagement.domain.model.InterviewRecord;
import com.aijobhunter.applicationmanagement.domain.model.JobApplicationAggregate;
import com.aijobhunter.applicationmanagement.domain.model.TimelineEvent;
import com.aijobhunter.common.error.ApiException;
import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.applicationmanagement.application.port.JobSnapshot;
import com.aijobhunter.applicationmanagement.application.port.ProfileSnapshot;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ApplicationManagementApplicationService {

    private final ProfileQueryPort profileQueryPort;
    private final JobQueryPort jobQueryPort;
    private final ResumeOptimizationQueryPort optimizationQueryPort;
    private final ApplicationRepositoryPort repository;
    private final ApplicationMapper mapper;
    private final ApplicationStatusWorkflow workflow;

    public ApplicationManagementApplicationService(
            ProfileQueryPort profileQueryPort,
            JobQueryPort jobQueryPort,
            ResumeOptimizationQueryPort optimizationQueryPort,
            ApplicationRepositoryPort repository,
            ApplicationMapper mapper,
            ApplicationStatusWorkflow workflow) {
        this.profileQueryPort = profileQueryPort;
        this.jobQueryPort = jobQueryPort;
        this.optimizationQueryPort = optimizationQueryPort;
        this.repository = repository;
        this.mapper = mapper;
        this.workflow = workflow;
    }

    @Transactional
    public ApplicationResponse create(UserPrincipal principal, CreateApplicationRequest request) {
        ProfileSnapshot profile = profileQueryPort.getProfile(principal, request.profileId());
        JobSnapshot job = jobQueryPort
                .findJob(principal.getTenantId(), request.jobId())
                .orElseThrow(() -> ApiException.notFound("Job not found: " + request.jobId()));

        if (repository.findByProfileAndJob(principal.getTenantId(), request.profileId(), request.jobId()).isPresent()) {
            throw ApiException.conflict("Application already exists for this profile and job");
        }

        UUID optimizationId = request.resumeOptimizationId();
        if (optimizationId != null) {
            var opt = optimizationQueryPort
                    .find(principal, optimizationId)
                    .orElseThrow(() -> ApiException.notFound("Resume optimization not found: " + optimizationId));
            if (!opt.profileId().equals(request.profileId()) || !opt.jobId().equals(request.jobId())) {
                throw ApiException.badRequest("Resume optimization is not linked to the same profile and job");
            }
        }

        JobApplicationAggregate app = new JobApplicationAggregate(
                UUID.randomUUID(),
                principal.getTenantId(),
                principal.getUserId(),
                profile.id(),
                job.id(),
                optimizationId,
                request.coverLetterRef(),
                job.title(),
                job.company());

        if (request.recruiterName() != null || request.recruiterEmail() != null) {
            app.updateRecruiter(
                    request.recruiterName(),
                    request.recruiterEmail(),
                    request.recruiterPhone(),
                    request.recruiterCompany());
        }

        List<ApplicationNote> notes = new ArrayList<>();
        if (request.initialNote() != null && !request.initialNote().isBlank()) {
            notes.add(new ApplicationNote(
                    UUID.randomUUID(), principal.getUserId(), request.initialNote().trim(), Instant.now()));
        }
        app.setNotesJson(mapper.toJson(notes));

        List<InterviewRecord> interviews = new ArrayList<>();
        if (request.interview() != null) {
            interviews.add(toInterview(request.interview()));
            app.setInterviewCount(1);
            app.setNextInterviewAt(request.interview().scheduledAt());
        }
        app.setInterviewsJson(mapper.toJson(interviews));

        List<FollowUpReminder> followUps = new ArrayList<>();
        if (request.followUpAt() != null) {
            followUps.add(new FollowUpReminder(
                    UUID.randomUUID(), request.followUpAt(), "GENERAL", "Initial follow-up", false, null));
            app.setNextFollowUpAt(request.followUpAt());
        }
        app.setFollowUpsJson(mapper.toJson(followUps));

        if (request.offer() != null) {
            app.recordOffer(
                    request.offer().amount(),
                    request.offer().currency(),
                    request.offer().deadline(),
                    request.offer().notes());
        }

        recomputeMetrics(app, notes, interviews, followUps);
        JobApplicationAggregate saved = repository.save(app);

        appendTimeline(saved, "APPLICATION_CREATED", null, saved.getStatus().name(), "Application created", principal);
        appendActivity(saved, "CREATED", "Application created for " + saved.getTitleSnapshot(), principal);
        appendAudit(saved, "application.create", "Created application", principal);
        emitAnalytics(saved, "application.created", principal);

        return toFullResponse(saved);
    }

    @Transactional(readOnly = true)
    public ApplicationResponse get(UserPrincipal principal, UUID id) {
        JobApplicationAggregate app = loadAuthorized(principal, id);
        return toFullResponse(app);
    }

    @Transactional
    public ApplicationResponse updateStatus(UserPrincipal principal, UUID id, StatusUpdateRequest request) {
        JobApplicationAggregate app = loadAuthorized(principal, id);
        ApplicationStatus target = request.status();
        if (!workflow.canTransition(app.getStatus(), target)) {
            throw ApiException.badRequest(
                    "Cannot transition from " + app.getStatus() + " to " + target
                            + ". Allowed: " + workflow.allowedTargets(app.getStatus()));
        }

        ApplicationStatus from = app.transitionTo(target, request.reason());

        if (request.recruiter() != null) {
            app.updateRecruiter(
                    request.recruiter().name(),
                    request.recruiter().email(),
                    request.recruiter().phone(),
                    request.recruiter().company());
        }

        List<ApplicationNote> notes = new ArrayList<>(mapper.readNotes(app.getNotesJson()));
        if (request.note() != null && !request.note().isBlank()) {
            notes.add(new ApplicationNote(
                    UUID.randomUUID(), principal.getUserId(), request.note().trim(), Instant.now()));
            app.setNotesJson(mapper.toJson(notes));
        }

        List<InterviewRecord> interviews = new ArrayList<>(mapper.readInterviews(app.getInterviewsJson()));
        if (request.interview() != null) {
            interviews.add(toInterview(request.interview()));
            app.setInterviewsJson(mapper.toJson(interviews));
            app.setInterviewCount(interviews.size());
            interviews.stream()
                    .map(InterviewRecord::scheduledAt)
                    .filter(t -> t != null && t.isAfter(Instant.now()))
                    .min(Comparator.naturalOrder())
                    .ifPresent(app::setNextInterviewAt);
        }

        List<FollowUpReminder> followUps = new ArrayList<>(mapper.readFollowUps(app.getFollowUpsJson()));
        if (request.followUpAt() != null) {
            followUps.add(new FollowUpReminder(
                    UUID.randomUUID(),
                    request.followUpAt(),
                    "STATUS_FOLLOW_UP",
                    "Follow-up after " + target,
                    false,
                    null));
            app.setFollowUpsJson(mapper.toJson(followUps));
            app.setNextFollowUpAt(request.followUpAt());
        }

        if (request.offer() != null) {
            app.recordOffer(
                    request.offer().amount(),
                    request.offer().currency(),
                    request.offer().deadline(),
                    request.offer().notes());
        }

        recomputeMetrics(app, notes, interviews, followUps);
        JobApplicationAggregate saved = repository.save(app);

        appendTimeline(
                saved,
                "STATUS_CHANGED",
                from.name(),
                target.name(),
                request.reason() == null ? "Status updated to " + target : request.reason(),
                principal);
        appendActivity(
                saved,
                "STATUS_CHANGE",
                "Status " + from + " → " + target,
                principal);
        appendAudit(saved, "application.status", from + "->" + target, principal);
        emitAnalytics(saved, "application.status_changed", principal);

        if (target == ApplicationStatus.REJECTED) {
            emitAnalytics(saved, "application.rejected", principal);
        } else if (target == ApplicationStatus.WITHDRAWN) {
            emitAnalytics(saved, "application.withdrawn", principal);
        } else if (target == ApplicationStatus.OFFER || target == ApplicationStatus.ACCEPTED) {
            emitAnalytics(saved, "application.offer", principal);
        }

        return toFullResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ApplicationSummaryResponse> listByProfile(UserPrincipal principal, UUID profileId) {
        profileQueryPort.getProfile(principal, profileId);
        List<JobApplicationAggregate> apps = repository.findByProfile(principal.getTenantId(), profileId);
        if (!isElevated(principal)) {
            apps = apps.stream().filter(a -> a.getOwnerUserId().equals(principal.getUserId())).toList();
        }
        return apps.stream().map(mapper::toSummary).toList();
    }

    @Transactional(readOnly = true)
    public DashboardResponse dashboard(UserPrincipal principal) {
        List<JobApplicationAggregate> apps = isElevated(principal)
                ? repository.findByTenant(principal.getTenantId())
                : repository.findByOwner(principal.getTenantId(), principal.getUserId());

        Map<ApplicationStatus, Long> byStatus = apps.stream()
                .collect(Collectors.groupingBy(JobApplicationAggregate::getStatus, Collectors.counting()));
        Map<String, Long> counts = new LinkedHashMap<>();
        for (ApplicationStatus s : ApplicationStatus.values()) {
            counts.put(s.name(), byStatus.getOrDefault(s, 0L));
        }

        Instant now = Instant.now();
        long openFollowUps = apps.stream()
                .filter(a -> a.getNextFollowUpAt() != null && !a.getNextFollowUpAt().isBefore(now))
                .count();
        long upcomingInterviews = apps.stream()
                .filter(a -> a.getNextInterviewAt() != null && !a.getNextInterviewAt().isBefore(now))
                .count();

        List<ApplicationSummaryResponse> recent = apps.stream()
                .sorted(Comparator.comparing(JobApplicationAggregate::getUpdatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(10)
                .map(mapper::toSummary)
                .toList();

        List<ApplicationSummaryResponse> needingFollowUp = apps.stream()
                .filter(a -> a.getNextFollowUpAt() != null && !a.getStatus().isTerminal())
                .sorted(Comparator.comparing(JobApplicationAggregate::getNextFollowUpAt))
                .limit(10)
                .map(mapper::toSummary)
                .toList();

        Map<String, Object> metrics = new LinkedHashMap<>();
        metrics.put("conversionToInterview", conversionRate(apps, ApplicationStatus.INTERVIEW));
        metrics.put("conversionToOffer", conversionRate(apps, ApplicationStatus.OFFER));
        metrics.put("activePipeline", apps.stream().filter(a -> !a.getStatus().isTerminal()).count());

        return new DashboardResponse(
                apps.size(),
                counts,
                openFollowUps,
                upcomingInterviews,
                counts.getOrDefault(ApplicationStatus.OFFER.name(), 0L)
                        + counts.getOrDefault(ApplicationStatus.ACCEPTED.name(), 0L),
                counts.getOrDefault(ApplicationStatus.REJECTED.name(), 0L),
                counts.getOrDefault(ApplicationStatus.WITHDRAWN.name(), 0L),
                recent,
                needingFollowUp,
                metrics);
    }

    private double conversionRate(List<JobApplicationAggregate> apps, ApplicationStatus target) {
        if (apps.isEmpty()) {
            return 0.0;
        }
        long hit = apps.stream()
                .filter(a -> a.getStatus() == target
                        || a.getStatus() == ApplicationStatus.OFFER
                        || a.getStatus() == ApplicationStatus.ACCEPTED
                        || (target == ApplicationStatus.INTERVIEW
                                && (a.getStatus() == ApplicationStatus.INTERVIEW
                                        || a.getStatus() == ApplicationStatus.OFFER
                                        || a.getStatus() == ApplicationStatus.ACCEPTED)))
                .count();
        return Math.round((hit * 1000.0 / apps.size())) / 1000.0;
    }

    private ApplicationResponse toFullResponse(JobApplicationAggregate app) {
        return mapper.toResponse(app, repository.listTimeline(app.getId()), repository.listActivity(app.getId()));
    }

    private JobApplicationAggregate loadAuthorized(UserPrincipal principal, UUID id) {
        JobApplicationAggregate app = repository
                .findByIdAndTenant(id, principal.getTenantId())
                .orElseThrow(() -> ApiException.notFound("Application not found: " + id));
        if (!isElevated(principal) && !app.getOwnerUserId().equals(principal.getUserId())) {
            throw ApiException.forbidden("Not allowed to access another user's application");
        }
        return app;
    }

    private void recomputeMetrics(
            JobApplicationAggregate app,
            List<ApplicationNote> notes,
            List<InterviewRecord> interviews,
            List<FollowUpReminder> followUps) {
        Map<String, Object> metrics = new LinkedHashMap<>();
        metrics.put("statusVersion", app.getStatusVersion());
        metrics.put("noteCount", notes.size());
        metrics.put("interviewCount", interviews.size());
        metrics.put("openFollowUps", followUps.stream().filter(f -> !f.completed()).count());
        metrics.put("hasRecruiter", app.getRecruiterName() != null || app.getRecruiterEmail() != null);
        metrics.put("hasOptimization", app.getResumeOptimizationId() != null);
        metrics.put("hasCoverLetterRef", app.getCoverLetterRef() != null);
        metrics.put("daysInPipeline", daysSince(app.getCreatedAt()));
        app.setMetricsJson(mapper.toJson(metrics));
    }

    private static long daysSince(Instant createdAt) {
        if (createdAt == null) {
            return 0;
        }
        return Math.max(0, (Instant.now().getEpochSecond() - createdAt.getEpochSecond()) / 86400);
    }

    private InterviewRecord toInterview(InterviewDto dto) {
        return new InterviewRecord(
                UUID.randomUUID(),
                dto.interviewType(),
                dto.scheduledAt(),
                dto.location(),
                dto.interviewers(),
                dto.outcome(),
                dto.notes(),
                dto.status() == null ? "SCHEDULED" : dto.status());
    }

    private void appendTimeline(
            JobApplicationAggregate app,
            String type,
            String from,
            String to,
            String detail,
            UserPrincipal principal) {
        repository.saveTimeline(new TimelineEvent(
                UUID.randomUUID(),
                principal.getTenantId(),
                app.getId(),
                type,
                from,
                to,
                detail,
                principal.getUserId()));
    }

    private void appendActivity(JobApplicationAggregate app, String type, String summary, UserPrincipal principal) {
        repository.saveActivity(new ActivityEntry(
                UUID.randomUUID(),
                principal.getTenantId(),
                app.getId(),
                type,
                summary,
                null,
                principal.getUserId()));
    }

    private void appendAudit(JobApplicationAggregate app, String action, String detail, UserPrincipal principal) {
        repository.saveAudit(new ApplicationAuditEntry(
                UUID.randomUUID(), principal.getTenantId(), app.getId(), action, principal.getUserId(), detail));
    }

    private void emitAnalytics(JobApplicationAggregate app, String eventName, UserPrincipal principal) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("applicationId", app.getId().toString());
        payload.put("status", app.getStatus().name());
        payload.put("profileId", app.getProfileId().toString());
        payload.put("jobId", app.getJobId().toString());
        repository.saveAnalytics(new AnalyticsEvent(
                UUID.randomUUID(),
                principal.getTenantId(),
                app.getId(),
                eventName,
                mapper.toJson(payload)));
    }

    private static boolean isElevated(UserPrincipal principal) {
        return principal.getRoles().contains("ORG_OWNER")
                || principal.getRoles().contains("ORG_ADMIN")
                || principal.getRoles().contains("RECRUITER")
                || principal.getRoles().contains("PLATFORM_ADMIN");
    }
}
