package com.aijobhunter.applicationmanagement.infrastructure.web;

import com.aijobhunter.applicationmanagement.application.dto.ApplicationManagementDtos.ApplicationResponse;
import com.aijobhunter.applicationmanagement.application.dto.ApplicationManagementDtos.ApplicationSummaryResponse;
import com.aijobhunter.applicationmanagement.application.dto.ApplicationManagementDtos.CreateApplicationRequest;
import com.aijobhunter.applicationmanagement.application.dto.ApplicationManagementDtos.DashboardResponse;
import com.aijobhunter.applicationmanagement.application.dto.ApplicationManagementDtos.StatusUpdateRequest;
import com.aijobhunter.applicationmanagement.application.service.ApplicationManagementApplicationService;
import com.aijobhunter.common.security.Roles;
import com.aijobhunter.common.security.SecurityUtils;
import com.aijobhunter.common.web.ApiPaths;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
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
 * Application Management REST API — canonical owner of {@code /api/v1/applications}.
 * Legacy tracker lives at {@code /api/v1/legacy/applications}.
 */
@RestController("applicationManagementController")
@RequestMapping(ApiPaths.API_V1 + "/applications")
@Tag(
        name = "Application Management",
        description = "Canonical application tracker (profile, job, resume optimization). "
                + "Replaces legacy /api/v1/legacy/applications for new clients.")
@PreAuthorize(Roles.HAS_ORG_MEMBER)
public class ApplicationManagementController {

    private final ApplicationManagementApplicationService service;

    public ApplicationManagementController(ApplicationManagementApplicationService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create an application linked to profile and job")
    @ApiResponse(
            responseCode = "201",
            description = "Application created",
            content = @Content(schema = @Schema(implementation = ApplicationResponse.class)))
    public ApplicationResponse create(@Valid @RequestBody CreateApplicationRequest request) {
        return service.create(SecurityUtils.requirePrincipal(), request);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get application by id")
    public ApplicationResponse get(@PathVariable UUID id) {
        return service.get(SecurityUtils.requirePrincipal(), id);
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "Transition application status with optional interview/offer/note/follow-up")
    public ApplicationResponse updateStatus(
            @PathVariable UUID id, @Valid @RequestBody StatusUpdateRequest request) {
        return service.updateStatus(SecurityUtils.requirePrincipal(), id, request);
    }

    @GetMapping("/profile/{profileId}")
    @Operation(summary = "List applications for a profile")
    public List<ApplicationSummaryResponse> listByProfile(@PathVariable UUID profileId) {
        return service.listByProfile(SecurityUtils.requirePrincipal(), profileId);
    }

    @GetMapping("/dashboard")
    @Operation(summary = "Application dashboard metrics and pipeline snapshot")
    public DashboardResponse dashboard() {
        return service.dashboard(SecurityUtils.requirePrincipal());
    }
}
