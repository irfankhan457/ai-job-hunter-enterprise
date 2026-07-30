package com.aijobhunter.candidateintelligence.infrastructure.web;

import com.aijobhunter.common.security.Roles;
import com.aijobhunter.common.security.SecurityUtils;
import com.aijobhunter.common.web.ApiPaths;
import com.aijobhunter.candidateintelligence.application.dto.CandidateIntelligenceDtos.AnalysisResponse;
import com.aijobhunter.candidateintelligence.application.service.CandidateIntelligenceApplicationService;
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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.API_V1 + "/candidate-intelligence")
@Tag(name = "Candidate Intelligence", description = "Career understanding from Profile Intelligence + AI Platform")
@PreAuthorize(Roles.HAS_ORG_MEMBER)
public class CandidateIntelligenceController {

    private final CandidateIntelligenceApplicationService service;

    public CandidateIntelligenceController(CandidateIntelligenceApplicationService service) {
        this.service = service;
    }

    @PostMapping("/analyze/{profileId}")
    @Operation(summary = "Analyze a canonical profile and store an intelligence report")
    @ApiResponse(
            responseCode = "200",
            description = "Analysis completed",
            content = @Content(schema = @Schema(implementation = AnalysisResponse.class)))
    public AnalysisResponse analyze(@PathVariable UUID profileId) {
        return service.analyze(SecurityUtils.requirePrincipal(), profileId);
    }

    @GetMapping("/{analysisId}")
    @Operation(summary = "Get a stored intelligence analysis")
    public AnalysisResponse get(@PathVariable UUID analysisId) {
        return service.get(SecurityUtils.requirePrincipal(), analysisId);
    }
}
