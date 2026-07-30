package com.aijobhunter.applications.application;

import com.aijobhunter.applications.domain.ApplicationStage;
import com.aijobhunter.applications.domain.event.ApplicationStageChangedEvent;
import com.aijobhunter.applications.domain.model.ApplicationTimelineEvent;
import com.aijobhunter.applications.domain.model.JobApplication;
import com.aijobhunter.applications.domain.port.in.ApplicationCommands.ApplicationView;
import com.aijobhunter.applications.domain.port.in.ApplicationCommands.CreateCommand;
import com.aijobhunter.applications.domain.port.in.ApplicationCommands.PipelineView;
import com.aijobhunter.applications.domain.port.in.ApplicationCommands.TimelineView;
import com.aijobhunter.applications.domain.port.in.ApplicationCommands.TransitionCommand;
import com.aijobhunter.applications.domain.port.in.ApplicationCommands.UpdateCommand;
import com.aijobhunter.applications.domain.port.in.ApplicationUseCases;
import com.aijobhunter.applications.domain.port.out.ApplicationRepositoryPort;
import com.aijobhunter.common.ddd.DomainEventPublisher;
import com.aijobhunter.common.ddd.DomainException;
import com.aijobhunter.common.error.ApiException;
import com.aijobhunter.common.port.JobQueryPort;
import com.aijobhunter.common.port.JobQueryPort.JobSnapshot;
import com.aijobhunter.common.port.ProfileQueryPort;
import com.aijobhunter.common.port.ProfileQueryPort.ProfileSnapshot;
import com.aijobhunter.common.security.UserPrincipal;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Application service (hexagonal use-case implementation / inbound adapter orchestrator).
 */
@Service
public class ApplicationApplicationService implements ApplicationUseCases {

    private final ApplicationRepositoryPort applicationRepository;
    private final ProfileQueryPort profileQueryPort;
    private final JobQueryPort jobQueryPort;
    private final DomainEventPublisher domainEventPublisher;

    public ApplicationApplicationService(
            ApplicationRepositoryPort applicationRepository,
            ProfileQueryPort profileQueryPort,
            JobQueryPort jobQueryPort,
            DomainEventPublisher domainEventPublisher) {
        this.applicationRepository = applicationRepository;
        this.profileQueryPort = profileQueryPort;
        this.jobQueryPort = jobQueryPort;
        this.domainEventPublisher = domainEventPublisher;
    }

    @Override
    @Transactional
    public ApplicationView create(UserPrincipal principal, CreateCommand command) {
        ProfileSnapshot profile = profileQueryPort.requireMine(principal.getTenantId(), principal.getUserId());
        JobSnapshot job = jobQueryPort.require(principal.getTenantId(), command.jobId());

        applicationRepository
                .findByUserAndJob(principal.getTenantId(), principal.getUserId(), job.id())
                .ifPresent(existing -> {
                    throw ApiException.conflict("Application already exists for this job");
                });

        JobApplication application = JobApplication.create(
                principal.getTenantId(),
                profile.id(),
                principal.getUserId(),
                job.id(),
                command.notes(),
                job.title(),
                job.company());
        applicationRepository.save(application);
        applicationRepository.saveTimeline(ApplicationTimelineEvent.ofCreated(application));
        domainEventPublisher.publishAll(application.pullDomainEvents());
        return toView(application, job);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ApplicationView> list(UserPrincipal principal) {
        List<JobApplication> apps =
                applicationRepository.findAllForUser(principal.getTenantId(), principal.getUserId());
        Map<UUID, JobSnapshot> jobsById = jobQueryPort.findByIds(
                principal.getTenantId(),
                apps.stream().map(JobApplication::getJobId).distinct().toList());
        return apps.stream()
                .map(app -> {
                    JobSnapshot job = jobsById.get(app.getJobId());
                    return job == null ? toViewWithoutJob(app) : toView(app, job);
                })
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ApplicationView get(UserPrincipal principal, UUID id) {
        JobApplication app = requireMine(principal, id);
        return toView(app, jobQueryPort.require(principal.getTenantId(), app.getJobId()));
    }

    @Override
    @Transactional
    public ApplicationView transition(UserPrincipal principal, UUID id, TransitionCommand command) {
        JobApplication app = requireMine(principal, id);
        ApplicationStage target;
        try {
            target = ApplicationStage.valueOf(command.stage().trim().toUpperCase());
        } catch (Exception ex) {
            throw ApiException.badRequest("Invalid stage: " + command.stage());
        }

        JobSnapshot job = jobQueryPort.require(principal.getTenantId(), app.getJobId());
        ApplicationStage from = app.getStage();
        try {
            ApplicationStageChangedEvent changed =
                    app.transitionTo(target, principal.getUserId(), command.notes(), job.title());
            applicationRepository.save(app);
            applicationRepository.saveTimeline(
                    ApplicationTimelineEvent.ofTransition(
                            app, from, changed.toStage(), principal.getUserId(), command.notes()));
            domainEventPublisher.publishAll(app.pullDomainEvents());
            return toView(app, job);
        } catch (DomainException ex) {
            throw ApiException.badRequest(ex.getMessage());
        }
    }

    @Override
    @Transactional
    public ApplicationView update(UserPrincipal principal, UUID id, UpdateCommand command) {
        JobApplication app = requireMine(principal, id);
        app.updateMaterials(command.notes(), command.resumeDocumentId(), command.coverLetterDocumentId());
        applicationRepository.save(app);
        return toView(app, jobQueryPort.require(principal.getTenantId(), app.getJobId()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TimelineView> events(UserPrincipal principal, UUID id) {
        requireMine(principal, id);
        return applicationRepository.findTimeline(id).stream()
                .map(e -> new TimelineView(
                        e.getId(),
                        e.getFromStage(),
                        e.getToStage(),
                        e.getNote(),
                        e.getActorUserId(),
                        e.getCreatedAt()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PipelineView pipeline(UserPrincipal principal) {
        Map<String, Long> counts = new LinkedHashMap<>();
        Arrays.stream(ApplicationStage.values()).forEach(stage -> counts.put(
                stage.name(),
                applicationRepository.countByStage(principal.getTenantId(), principal.getUserId(), stage)));
        return new PipelineView(counts);
    }

    private JobApplication requireMine(UserPrincipal principal, UUID id) {
        return applicationRepository
                .findByIdForUser(id, principal.getTenantId(), principal.getUserId())
                .orElseThrow(() -> ApiException.notFound("Application not found"));
    }

    private static ApplicationView toView(JobApplication app, JobSnapshot job) {
        return new ApplicationView(
                app.getId(),
                app.getProfileId(),
                app.getJobId(),
                app.getStage(),
                app.getNotes(),
                app.getAppliedAt(),
                app.getResumeDocumentId(),
                app.getCoverLetterDocumentId(),
                job.title(),
                job.company(),
                job.location(),
                app.getCreatedAt(),
                app.getUpdatedAt());
    }

    private static ApplicationView toViewWithoutJob(JobApplication app) {
        return new ApplicationView(
                app.getId(),
                app.getProfileId(),
                app.getJobId(),
                app.getStage(),
                app.getNotes(),
                app.getAppliedAt(),
                app.getResumeDocumentId(),
                app.getCoverLetterDocumentId(),
                null,
                null,
                null,
                app.getCreatedAt(),
                app.getUpdatedAt());
    }
}
