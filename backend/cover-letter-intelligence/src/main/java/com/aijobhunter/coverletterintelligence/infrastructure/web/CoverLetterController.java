package com.aijobhunter.coverletterintelligence.infrastructure.web;

import com.aijobhunter.common.security.Roles;
import com.aijobhunter.common.security.SecurityUtils;
import com.aijobhunter.common.web.ApiPaths;
import com.aijobhunter.common.web.PageResponse;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.ATSReviewResponse;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.ApprovalRequest;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.CreateWorkspaceRequest;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.DashboardResponse;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.ExportMetadataResponse;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.FinalVersionResponse;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.GenerateCoverLetterRequest;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.GeneratedCoverLetterResponse;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.OptimizationHistoryResponse;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.OptimizationResponse;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.OptimizeCoverLetterRequest;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.QualityScoreResponse;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.ReviewRequest;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.ReviewResponse;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.TemplateResponse;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.UpdateWorkspaceRequest;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.VersionComparisonResponse;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.VersionResponse;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.WorkspaceResponse;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.WorkspaceSummaryResponse;
import com.aijobhunter.coverletterintelligence.application.service.CoverLetterApplicationService;
import com.aijobhunter.coverletterintelligence.application.support.CoverLetterPageSupport;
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
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.API_V1 + "/cover-letter-intelligence")
@Tag(
        name = "Cover Letter Intelligence",
        description = "Cover letter generation, optimization, review, ATS, and finalization")
@PreAuthorize(Roles.HAS_ORG_MEMBER)
public class CoverLetterController {

    private final CoverLetterApplicationService service;

    public CoverLetterController(CoverLetterApplicationService service) {
        this.service = service;
    }

    @PostMapping("/workspaces")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create cover letter workspace")
    @ApiResponse(
            responseCode = "201",
            description = "Created",
            content = @Content(schema = @Schema(implementation = WorkspaceResponse.class)))
    public WorkspaceResponse create(@Valid @RequestBody CreateWorkspaceRequest request) {
        return service.createWorkspace(SecurityUtils.requirePrincipal(), request);
    }

    @GetMapping("/workspaces")
    @Operation(summary = "List my cover letter workspaces (optional page/size for pagination)")
    public Object list(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String sort) {
        if (CoverLetterPageSupport.isPaged(page, size)) {
            return service.listWorkspacesPaged(SecurityUtils.requirePrincipal(), page, size, sort);
        }
        return service.listWorkspaces(SecurityUtils.requirePrincipal());
    }

    @GetMapping("/workspaces/{id}")
    @Operation(summary = "Get cover letter workspace")
    public WorkspaceResponse get(@PathVariable("id") UUID workspaceId) {
        return service.getWorkspace(SecurityUtils.requirePrincipal(), workspaceId);
    }

    @PutMapping("/workspaces/{id}")
    @Operation(summary = "Update workspace preferences / links / template selection")
    public WorkspaceResponse update(
            @PathVariable("id") UUID workspaceId, @Valid @RequestBody UpdateWorkspaceRequest request) {
        return service.updateWorkspace(SecurityUtils.requirePrincipal(), workspaceId, request);
    }

    @DeleteMapping("/workspaces/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Archive (soft-delete) cover letter workspace")
    public void delete(@PathVariable("id") UUID workspaceId) {
        service.archiveWorkspace(SecurityUtils.requirePrincipal(), workspaceId);
    }

    @GetMapping("/workspaces/{id}/versions")
    @Operation(summary = "List versions for a workspace (optional page/size)")
    public Object listVersions(
            @PathVariable("id") UUID workspaceId,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String sort) {
        if (CoverLetterPageSupport.isPaged(page, size)) {
            return service.listVersionsPaged(SecurityUtils.requirePrincipal(), workspaceId, page, size, sort);
        }
        return service.listVersions(SecurityUtils.requirePrincipal(), workspaceId);
    }

    @GetMapping("/workspaces/{id}/versions/{versionId}")
    @Operation(summary = "Get a specific version")
    public VersionResponse getVersion(
            @PathVariable("id") UUID workspaceId, @PathVariable("versionId") UUID versionId) {
        return service.getVersion(SecurityUtils.requirePrincipal(), workspaceId, versionId);
    }

    @PostMapping("/workspaces/{id}/generate")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Generate AI cover letter (deterministic structure + AI wording enrichment)")
    @ApiResponse(responseCode = "201", description = "Generated")
    @ApiResponse(responseCode = "409", description = "Version conflict")
    public GeneratedCoverLetterResponse generate(
            @PathVariable("id") UUID workspaceId,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @RequestBody(required = false) @Valid GenerateCoverLetterRequest request) {
        return service.generate(SecurityUtils.requirePrincipal(), workspaceId, request, idempotencyKey);
    }

    @PostMapping("/workspaces/{id}/regenerate")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Regenerate cover letter as a new version (parent-linked)")
    @ApiResponse(responseCode = "201", description = "Regenerated")
    @ApiResponse(responseCode = "409", description = "Version conflict")
    public GeneratedCoverLetterResponse regenerate(
            @PathVariable("id") UUID workspaceId,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @RequestBody(required = false) @Valid GenerateCoverLetterRequest request) {
        return service.regenerate(SecurityUtils.requirePrincipal(), workspaceId, request, idempotencyKey);
    }

    @GetMapping("/workspaces/{id}/generated")
    @Operation(summary = "List AI-generated cover letter versions (optional page/size)")
    public Object listGenerated(
            @PathVariable("id") UUID workspaceId,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String sort) {
        if (CoverLetterPageSupport.isPaged(page, size)) {
            return service.listGeneratedPaged(SecurityUtils.requirePrincipal(), workspaceId, page, size, sort);
        }
        return service.listGenerated(SecurityUtils.requirePrincipal(), workspaceId);
    }

    @GetMapping("/workspaces/{id}/generated/{versionId}")
    @Operation(summary = "Get a specific AI-generated cover letter version with generation metadata")
    public GeneratedCoverLetterResponse getGenerated(
            @PathVariable("id") UUID workspaceId, @PathVariable("versionId") UUID versionId) {
        return service.getGenerated(SecurityUtils.requirePrincipal(), workspaceId, versionId);
    }

    @PostMapping("/workspaces/{id}/optimize")
    @Operation(summary = "Optimize existing cover letter (quality scores, suggestions, optional AI wording)")
    @ApiResponse(responseCode = "200", description = "Optimized")
    @ApiResponse(responseCode = "409", description = "Version conflict")
    public OptimizationResponse optimize(
            @PathVariable("id") UUID workspaceId,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @RequestBody(required = false) @Valid OptimizeCoverLetterRequest request) {
        return service.optimize(SecurityUtils.requirePrincipal(), workspaceId, request, idempotencyKey);
    }

    @GetMapping("/workspaces/{id}/quality")
    @Operation(summary = "Get deterministic quality scores for active/latest version")
    public QualityScoreResponse quality(@PathVariable("id") UUID workspaceId) {
        return service.getQuality(SecurityUtils.requirePrincipal(), workspaceId);
    }

    @GetMapping("/workspaces/{id}/comparison")
    @Operation(summary = "Compare latest two versions (sections, quality delta, improvement score)")
    public VersionComparisonResponse comparison(@PathVariable("id") UUID workspaceId) {
        return service.getComparison(SecurityUtils.requirePrincipal(), workspaceId);
    }

    @GetMapping("/workspaces/{id}/optimization-history")
    @Operation(summary = "List optimization history for workspace (optional page/size returns PageResponse)")
    public Object optimizationHistory(
            @PathVariable("id") UUID workspaceId,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String sort) {
        if (CoverLetterPageSupport.isPaged(page, size)) {
            return service.optimizationHistoryPaged(
                    SecurityUtils.requirePrincipal(), workspaceId, page, size, sort);
        }
        return service.optimizationHistory(SecurityUtils.requirePrincipal(), workspaceId);
    }

    @PostMapping("/workspaces/{id}/review")
    @Operation(summary = "Run deterministic review/ATS evaluation with optional AI explanation")
    public ReviewResponse review(
            @PathVariable("id") UUID workspaceId,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @RequestBody(required = false) @Valid ReviewRequest request) {
        return service.review(SecurityUtils.requirePrincipal(), workspaceId, request, idempotencyKey);
    }

    @PostMapping("/workspaces/{id}/approve")
    @Operation(summary = "Approve and finalize a cover letter version")
    public FinalVersionResponse approve(
            @PathVariable("id") UUID workspaceId,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @RequestBody(required = false) @Valid ApprovalRequest request) {
        return service.approve(SecurityUtils.requirePrincipal(), workspaceId, request, idempotencyKey);
    }

    @PostMapping("/workspaces/{id}/reject")
    @Operation(summary = "Reject a cover letter version")
    public ReviewResponse reject(
            @PathVariable("id") UUID workspaceId,
            @RequestBody(required = false) @Valid ApprovalRequest request) {
        return service.reject(SecurityUtils.requirePrincipal(), workspaceId, request);
    }

    @GetMapping("/workspaces/{id}/reviews")
    @Operation(summary = "List review history (optional page/size)")
    public Object reviews(
            @PathVariable("id") UUID workspaceId,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String sort) {
        if (CoverLetterPageSupport.isPaged(page, size)) {
            return service.listReviewsPaged(SecurityUtils.requirePrincipal(), workspaceId, page, size, sort);
        }
        return service.listReviews(SecurityUtils.requirePrincipal(), workspaceId);
    }

    @GetMapping("/workspaces/{id}/ats")
    @Operation(summary = "Get latest ATS evaluation (or compute deterministic snapshot)")
    public ATSReviewResponse ats(@PathVariable("id") UUID workspaceId) {
        return service.getAts(SecurityUtils.requirePrincipal(), workspaceId);
    }

    @GetMapping("/workspaces/{id}/ats/history")
    @Operation(summary = "Paged ATS evaluation history")
    public PageResponse<ATSReviewResponse> atsHistory(
            @PathVariable("id") UUID workspaceId,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String sort) {
        return service.listAtsHistoryPaged(SecurityUtils.requirePrincipal(), workspaceId, page, size, sort);
    }

    @GetMapping("/workspaces/{id}/final")
    @Operation(summary = "Get final/approved version")
    public FinalVersionResponse finalVersion(@PathVariable("id") UUID workspaceId) {
        return service.getFinal(SecurityUtils.requirePrincipal(), workspaceId);
    }

    @GetMapping("/workspaces/{id}/export-metadata")
    @Operation(summary = "Get export metadata only (no file generation)")
    public ExportMetadataResponse exportMetadata(@PathVariable("id") UUID workspaceId) {
        return service.getExportMetadata(SecurityUtils.requirePrincipal(), workspaceId);
    }

    @GetMapping("/templates")
    @Operation(summary = "List available cover letter templates")
    public List<TemplateResponse> templates() {
        return service.listTemplates(SecurityUtils.requirePrincipal());
    }

    @GetMapping("/dashboard")
    @Operation(summary = "Cover letter dashboard summary")
    public DashboardResponse dashboard() {
        return service.dashboard(SecurityUtils.requirePrincipal());
    }
}
