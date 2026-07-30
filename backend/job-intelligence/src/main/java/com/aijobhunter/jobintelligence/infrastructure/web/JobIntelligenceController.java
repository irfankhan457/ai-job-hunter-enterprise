package com.aijobhunter.jobintelligence.infrastructure.web;

import com.aijobhunter.common.security.Roles;
import com.aijobhunter.common.security.SecurityUtils;
import com.aijobhunter.common.web.ApiPaths;
import com.aijobhunter.jobintelligence.application.dto.JobIntelligenceDtos.CreateJobRequest;
import com.aijobhunter.jobintelligence.application.dto.JobIntelligenceDtos.JobResponse;
import com.aijobhunter.jobintelligence.application.dto.JobIntelligenceDtos.MatchBatchResponse;
import com.aijobhunter.jobintelligence.application.dto.JobIntelligenceDtos.MatchResponse;
import com.aijobhunter.jobintelligence.application.service.JobIntelligenceApplicationService;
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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.API_V1 + "/job-intelligence")
@Tag(name = "Job Intelligence", description = "Job normalization, classification, and candidate matching")
@PreAuthorize(Roles.HAS_ORG_MEMBER)
public class JobIntelligenceController {

    private final JobIntelligenceApplicationService service;

    public JobIntelligenceController(JobIntelligenceApplicationService service) {
        this.service = service;
    }

    @PostMapping("/jobs")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Ingest and normalize a job posting")
    @ApiResponse(
            responseCode = "201",
            description = "Job stored (or existing duplicate returned)",
            content = @Content(schema = @Schema(implementation = JobResponse.class)))
    public JobResponse createJob(@Valid @RequestBody CreateJobRequest request) {
        return service.createJob(SecurityUtils.requirePrincipal(), request);
    }

    @PostMapping("/match/{profileId}")
    @Operation(summary = "Match a profile against tenant jobs and rank recommendations")
    public MatchBatchResponse match(@PathVariable UUID profileId) {
        return service.matchProfile(SecurityUtils.requirePrincipal(), profileId);
    }

    @GetMapping("/matches/{profileId}")
    @Operation(summary = "List stored ranked matches for a profile")
    public List<MatchResponse> listMatches(@PathVariable UUID profileId) {
        return service.listMatches(SecurityUtils.requirePrincipal(), profileId);
    }
}
