package com.aijobhunter.applications.adapter.in.web;

import com.aijobhunter.applications.domain.port.in.ApplicationCommands.ApplicationView;
import com.aijobhunter.applications.domain.port.in.ApplicationCommands.CreateCommand;
import com.aijobhunter.applications.domain.port.in.ApplicationCommands.PipelineView;
import com.aijobhunter.applications.domain.port.in.ApplicationCommands.TimelineView;
import com.aijobhunter.applications.domain.port.in.ApplicationCommands.TransitionCommand;
import com.aijobhunter.applications.domain.port.in.ApplicationCommands.UpdateCommand;
import com.aijobhunter.applications.domain.port.in.ApplicationUseCases;
import com.aijobhunter.applications.web.dto.ApplicationDtos.ApplicationResponse;
import com.aijobhunter.applications.web.dto.ApplicationDtos.CreateApplicationRequest;
import com.aijobhunter.applications.web.dto.ApplicationDtos.EventResponse;
import com.aijobhunter.applications.web.dto.ApplicationDtos.PipelineSummary;
import com.aijobhunter.applications.web.dto.ApplicationDtos.TransitionRequest;
import com.aijobhunter.applications.web.dto.ApplicationDtos.UpdateApplicationRequest;
import com.aijobhunter.common.security.Roles;
import com.aijobhunter.common.security.SecurityUtils;
import com.aijobhunter.common.web.ApiPaths;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Driving adapter: legacy applications BC.
 *
 * <p>Migration: primary Application Management Engine owns {@code /api/v1/applications}.
 * This legacy tracker remains under {@code /api/v1/legacy/applications} for backward compatibility
 * until clients migrate (see ADR 011 / architecture.md).
 */
@RestController
@RequestMapping(ApiPaths.API_V1 + "/legacy/applications")
@Tag(
        name = "Applications (Legacy)",
        description = "Deprecated path — migrate to Application Management (/api/v1/applications). "
                + "Legacy stage tracker retained for compatibility.")
@PreAuthorize(Roles.HAS_ORG_MEMBER)
public class ApplicationController {

    private final ApplicationUseCases applicationUseCases;

    public ApplicationController(ApplicationUseCases applicationUseCases) {
        this.applicationUseCases = applicationUseCases;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create an application for a job")
    @ApiResponse(responseCode = "409", description = "Application already exists for job")
    public ApplicationResponse create(@Valid @RequestBody CreateApplicationRequest request) {
        ApplicationView view = applicationUseCases.create(
                SecurityUtils.requirePrincipal(), new CreateCommand(request.jobId(), request.notes()));
        return toResponse(view);
    }

    @GetMapping
    @Operation(summary = "List applications for the current user")
    public List<ApplicationResponse> list() {
        return applicationUseCases.list(SecurityUtils.requirePrincipal()).stream()
                .map(ApplicationController::toResponse)
                .toList();
    }

    @GetMapping("/pipeline")
    @Operation(summary = "Pipeline counts by stage")
    public PipelineSummary pipeline() {
        PipelineView view = applicationUseCases.pipeline(SecurityUtils.requirePrincipal());
        return new PipelineSummary(view.countsByStage());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get application detail")
    public ApplicationResponse get(@PathVariable UUID id) {
        return toResponse(applicationUseCases.get(SecurityUtils.requirePrincipal(), id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update notes or linked document ids")
    public ApplicationResponse update(@PathVariable UUID id, @RequestBody UpdateApplicationRequest request) {
        ApplicationView view = applicationUseCases.update(
                SecurityUtils.requirePrincipal(),
                id,
                new UpdateCommand(request.notes(), request.resumeDocumentId(), request.coverLetterDocumentId()));
        return toResponse(view);
    }

    @PostMapping("/{id}/transition")
    @Operation(summary = "Transition application stage with domain invariant checks")
    @ApiResponse(responseCode = "400", description = "Illegal stage transition")
    public ApplicationResponse transition(@PathVariable UUID id, @Valid @RequestBody TransitionRequest request) {
        ApplicationView view = applicationUseCases.transition(
                SecurityUtils.requirePrincipal(), id, new TransitionCommand(request.stage(), request.notes()));
        return toResponse(view);
    }

    @GetMapping("/{id}/events")
    @Operation(summary = "List audited stage transition events")
    public List<EventResponse> events(@PathVariable UUID id) {
        return applicationUseCases.events(SecurityUtils.requirePrincipal(), id).stream()
                .map(ApplicationController::toEvent)
                .toList();
    }

    private static ApplicationResponse toResponse(ApplicationView view) {
        return new ApplicationResponse(
                view.id(),
                view.profileId(),
                view.jobId(),
                view.stage(),
                view.notes(),
                view.appliedAt(),
                view.resumeDocumentId(),
                view.coverLetterDocumentId(),
                view.jobTitle(),
                view.company(),
                view.location(),
                view.createdAt(),
                view.updatedAt());
    }

    private static EventResponse toEvent(TimelineView view) {
        return new EventResponse(
                view.id(), view.fromStage(), view.toStage(), view.note(), view.actorUserId(), view.createdAt());
    }
}
