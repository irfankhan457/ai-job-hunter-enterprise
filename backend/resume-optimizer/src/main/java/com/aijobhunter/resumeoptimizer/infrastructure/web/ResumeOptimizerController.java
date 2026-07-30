package com.aijobhunter.resumeoptimizer.infrastructure.web;

import com.aijobhunter.common.security.Roles;
import com.aijobhunter.common.security.SecurityUtils;
import com.aijobhunter.common.web.ApiPaths;
import com.aijobhunter.resumeoptimizer.application.dto.ResumeOptimizerDtos.HistoryResponse;
import com.aijobhunter.resumeoptimizer.application.dto.ResumeOptimizerDtos.OptimizationResponse;
import com.aijobhunter.resumeoptimizer.application.dto.ResumeOptimizerDtos.OptimizeRequest;
import com.aijobhunter.resumeoptimizer.application.service.ResumeOptimizerApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.UUID;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.API_V1 + "/resume-optimizer")
@Tag(
        name = "Resume Optimizer",
        description = "AI-powered resume optimization (snapshots only; never overwrites profile)")
@PreAuthorize(Roles.HAS_ORG_MEMBER)
public class ResumeOptimizerController {

    private final ResumeOptimizerApplicationService service;

    public ResumeOptimizerController(ResumeOptimizerApplicationService service) {
        this.service = service;
    }

    @PostMapping("/optimize/{profileId}/{jobId}")
    @Operation(summary = "Optimize a resume snapshot for a job without mutating the original profile")
    @ApiResponse(
            responseCode = "200",
            description = "Optimization report",
            content = @Content(schema = @Schema(implementation = OptimizationResponse.class)))
    public OptimizationResponse optimize(
            @PathVariable UUID profileId,
            @PathVariable UUID jobId,
            @RequestBody(required = false) OptimizeRequest request) {
        return service.optimize(SecurityUtils.requirePrincipal(), profileId, jobId, request);
    }

    @GetMapping("/{optimizationId}")
    @Operation(summary = "Get a stored optimization report by id")
    public OptimizationResponse get(@PathVariable UUID optimizationId) {
        return service.get(SecurityUtils.requirePrincipal(), optimizationId);
    }

    @GetMapping("/history/{profileId}")
    @Operation(summary = "List optimization history for a profile")
    public HistoryResponse history(@PathVariable UUID profileId) {
        return service.history(SecurityUtils.requirePrincipal(), profileId);
    }

    @PostMapping("/{optimizationId}/rollback")
    @Operation(summary = "Mark an optimization version as rolled back (profile remains unchanged)")
    public OptimizationResponse rollback(@PathVariable UUID optimizationId) {
        return service.rollback(SecurityUtils.requirePrincipal(), optimizationId);
    }
}
