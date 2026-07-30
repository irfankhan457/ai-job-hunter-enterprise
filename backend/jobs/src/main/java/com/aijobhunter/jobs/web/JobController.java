package com.aijobhunter.jobs.web;

import com.aijobhunter.common.security.Roles;
import com.aijobhunter.common.security.SecurityUtils;
import com.aijobhunter.common.web.ApiPaths;
import com.aijobhunter.common.web.PageResponse;
import com.aijobhunter.jobs.service.JobIngestionService;
import com.aijobhunter.jobs.web.dto.JobDtos.CreateJobRequest;
import com.aijobhunter.jobs.web.dto.JobDtos.CreateSourceRequest;
import com.aijobhunter.jobs.web.dto.JobDtos.ImportPayloadRequest;
import com.aijobhunter.jobs.web.dto.JobDtos.ImportResultResponse;
import com.aijobhunter.jobs.web.dto.JobDtos.JobResponse;
import com.aijobhunter.jobs.web.dto.JobDtos.SourceResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.API_V1 + "/jobs")
@Tag(name = "Jobs", description = "Job postings, import, and feed sources")
@PreAuthorize(Roles.HAS_ORG_MEMBER)
public class JobController {

    private final JobIngestionService jobIngestionService;

    public JobController(JobIngestionService jobIngestionService) {
        this.jobIngestionService = jobIngestionService;
    }

    @GetMapping
    @Operation(summary = "Search active job postings for the current tenant")
    @ApiResponse(responseCode = "200", description = "Paged job results")
    public PageResponse<JobResponse> search(
            @Parameter(description = "Free-text query") @RequestParam(required = false) String q,
            @Parameter(description = "Filter remote roles") @RequestParam(required = false) Boolean remote,
            @Parameter(description = "Location contains filter") @RequestParam(required = false) String location,
            @PageableDefault(size = 20) Pageable pageable) {
        return PageResponse.from(
                jobIngestionService.search(SecurityUtils.requirePrincipal(), q, remote, location, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a job posting by id")
    @ApiResponse(responseCode = "404", description = "Job not found in tenant")
    public JobResponse get(@PathVariable UUID id) {
        return jobIngestionService.get(SecurityUtils.requirePrincipal(), id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a manual job posting")
    public JobResponse create(@Valid @RequestBody CreateJobRequest request) {
        return jobIngestionService.createManualJob(SecurityUtils.requirePrincipal(), request);
    }

    @PostMapping("/import")
    @Operation(summary = "Import jobs from CSV or JSON payload")
    public ImportResultResponse importPayload(@Valid @RequestBody ImportPayloadRequest request) {
        return jobIngestionService.importPayload(SecurityUtils.requirePrincipal(), request);
    }

    @GetMapping("/sources")
    @Operation(summary = "List job feed sources")
    public List<SourceResponse> listSources() {
        return jobIngestionService.listSources(SecurityUtils.requirePrincipal());
    }

    @PostMapping("/sources")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize(Roles.HAS_ORG_ADMIN)
    @Operation(summary = "Create a job feed source (admin)")
    public SourceResponse createSource(@Valid @RequestBody CreateSourceRequest request) {
        return jobIngestionService.createSource(SecurityUtils.requirePrincipal(), request);
    }

    @DeleteMapping("/sources/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize(Roles.HAS_ORG_ADMIN)
    @Operation(summary = "Soft-delete a job feed source (admin)")
    public void deleteSource(@PathVariable UUID id) {
        jobIngestionService.deleteSource(SecurityUtils.requirePrincipal(), id);
    }

    @PostMapping("/sources/{id}/sync")
    @Operation(summary = "Sync RSS_FEED or JSON_FEED source")
    public ImportResultResponse syncSource(@PathVariable UUID id) {
        return jobIngestionService.syncSource(SecurityUtils.requirePrincipal(), id);
    }
}
