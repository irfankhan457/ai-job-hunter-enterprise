package com.aijobhunter.interviewintelligence.infrastructure.web;

import com.aijobhunter.common.security.Roles;
import com.aijobhunter.common.security.SecurityUtils;
import com.aijobhunter.common.web.ApiPaths;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.LearningPlanItemDto;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.LearningPlanResponse;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.LearningProgressResponse;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.ReadinessScoreResponse;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.RecommendationHistoryResponse;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.SkillGapsResponse;
import com.aijobhunter.interviewintelligence.application.dto.InterviewIntelligenceDtos.UpdateLearningItemRequest;
import com.aijobhunter.interviewintelligence.application.service.LearningIntelligenceApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.API_V1 + "/interview-intelligence/learning")
@Tag(name = "Interview Intelligence Learning", description = "Skill gaps, learning plans, readiness, progress")
@PreAuthorize(Roles.HAS_ORG_MEMBER)
public class LearningIntelligenceController {

    private final LearningIntelligenceApplicationService service;

    public LearningIntelligenceController(LearningIntelligenceApplicationService service) {
        this.service = service;
    }

    @PostMapping("/plan/{prepId}")
    @Operation(summary = "Generate learning plan from skill gaps")
    @ApiResponse(
            responseCode = "200",
            content = @Content(schema = @Schema(implementation = LearningPlanResponse.class)))
    public LearningPlanResponse generatePlan(@PathVariable UUID prepId) {
        return service.generatePlan(SecurityUtils.requirePrincipal(), prepId);
    }

    @PostMapping("/plan/{prepId}/refresh")
    @Operation(summary = "Refresh learning plan (replaces open TODO items)")
    public LearningPlanResponse refreshPlan(@PathVariable UUID prepId) {
        return service.refreshPlan(SecurityUtils.requirePrincipal(), prepId);
    }

    @GetMapping("/plan/{prepId}")
    @Operation(summary = "Get current learning plan")
    public LearningPlanResponse getPlan(@PathVariable UUID prepId) {
        return service.getPlan(SecurityUtils.requirePrincipal(), prepId);
    }

    @PutMapping("/plan/{prepId}/items/{itemId}")
    @Operation(summary = "Update learning item status (DONE/SKIPPED/TODO)")
    public LearningPlanItemDto updateItem(
            @PathVariable UUID prepId,
            @PathVariable UUID itemId,
            @Valid @RequestBody(required = false) UpdateLearningItemRequest request) {
        return service.updateItem(SecurityUtils.requirePrincipal(), prepId, itemId, request);
    }

    @GetMapping("/gaps/{prepId}")
    @Operation(summary = "Skill gap analysis from practice/mock/coverage signals")
    public SkillGapsResponse skillGaps(@PathVariable UUID prepId) {
        return service.skillGaps(SecurityUtils.requirePrincipal(), prepId);
    }

    @GetMapping("/readiness/{prepId}")
    @Operation(summary = "Compute and store readiness score (deterministic + optional AI explanation)")
    public ReadinessScoreResponse readiness(@PathVariable UUID prepId) {
        return service.readinessScore(SecurityUtils.requirePrincipal(), prepId);
    }

    @GetMapping("/progress/{prepId}")
    @Operation(summary = "Learning progress dashboard")
    public LearningProgressResponse progress(@PathVariable UUID prepId) {
        return service.progress(SecurityUtils.requirePrincipal(), prepId);
    }

    @GetMapping("/recommendations/{prepId}/history")
    @Operation(summary = "Recommendation / learning item history")
    public RecommendationHistoryResponse recommendationHistory(@PathVariable UUID prepId) {
        return service.recommendationHistory(SecurityUtils.requirePrincipal(), prepId);
    }
}
