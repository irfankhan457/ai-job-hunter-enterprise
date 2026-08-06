package com.aijobhunter.aicareercoach.infrastructure.web;

import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.CareerActionPlanResponse;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.CareerAnalysisResponse;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.CareerCoachResponse;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.CareerDashboardResponse;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.CareerGoalResponse;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.CareerHealthResponse;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.CareerMilestoneResponse;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.CareerMomentumResponse;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.CareerProgressHistoryResponse;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.CareerProgressResponse;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.CareerRecommendationResponse;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.CareerWorkspaceResponse;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.CareerWorkspaceSummaryResponse;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.CreateCareerWorkspaceRequest;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.UpdateCareerGoalRequest;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.UpdateCareerWorkspaceRequest;
import com.aijobhunter.aicareercoach.application.service.CareerCoachApplicationService;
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
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.API_V1 + "/ai-career-coach")
@Tag(
        name = "AI Career Coach",
        description =
                "Career coach workspaces, analysis, deterministic roadmaps/goals, and AI narrative enrichment")
@PreAuthorize(Roles.HAS_ORG_MEMBER)
public class CareerCoachController {

    private final CareerCoachApplicationService service;

    public CareerCoachController(CareerCoachApplicationService service) {
        this.service = service;
    }

    @PostMapping("/workspaces")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create career coach workspace")
    @ApiResponse(
            responseCode = "201",
            description = "Created",
            content = @Content(schema = @Schema(implementation = CareerWorkspaceResponse.class)))
    public CareerWorkspaceResponse create(@Valid @RequestBody CreateCareerWorkspaceRequest request) {
        return service.createWorkspace(SecurityUtils.requirePrincipal(), request);
    }

    @GetMapping("/workspaces")
    @Operation(summary = "List my career coach workspaces")
    public List<CareerWorkspaceSummaryResponse> list() {
        return service.listWorkspaces(SecurityUtils.requirePrincipal());
    }

    @GetMapping("/workspaces/{id}")
    @Operation(summary = "Get career coach workspace")
    public CareerWorkspaceResponse get(@PathVariable("id") UUID workspaceId) {
        return service.getWorkspace(SecurityUtils.requirePrincipal(), workspaceId);
    }

    @PutMapping("/workspaces/{id}")
    @Operation(summary = "Update workspace, goal, and/or roadmap metadata")
    public CareerWorkspaceResponse update(
            @PathVariable("id") UUID workspaceId, @Valid @RequestBody UpdateCareerWorkspaceRequest request) {
        return service.updateWorkspace(SecurityUtils.requirePrincipal(), workspaceId, request);
    }

    @DeleteMapping("/workspaces/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Archive (soft-delete) career coach workspace")
    public void delete(@PathVariable("id") UUID workspaceId) {
        service.archiveWorkspace(SecurityUtils.requirePrincipal(), workspaceId);
    }

    @GetMapping("/workspaces/{id}/progress")
    @Operation(summary = "Progress summary for a workspace")
    public CareerProgressResponse progress(@PathVariable("id") UUID workspaceId) {
        return service.progressSummary(SecurityUtils.requirePrincipal(), workspaceId);
    }

    @GetMapping("/dashboard")
    @Operation(summary = "Career coach dashboard summary")
    public CareerDashboardResponse dashboard() {
        return service.dashboard(SecurityUtils.requirePrincipal());
    }

    @PostMapping("/workspaces/{id}/analyze")
    @Operation(summary = "Run career coaching analysis (deterministic + optional AI narrative enrichment)")
    @ApiResponse(
            responseCode = "200",
            description = "Analysis complete",
            content = @Content(schema = @Schema(implementation = CareerAnalysisResponse.class)))
    public CareerAnalysisResponse analyze(@PathVariable("id") UUID workspaceId) {
        return service.analyzeWorkspace(SecurityUtils.requirePrincipal(), workspaceId);
    }

    @GetMapping("/workspaces/{id}/analysis")
    @Operation(summary = "Get latest stored coaching analysis")
    public CareerAnalysisResponse getAnalysis(@PathVariable("id") UUID workspaceId) {
        return service.getAnalysis(SecurityUtils.requirePrincipal(), workspaceId);
    }

    @GetMapping("/workspaces/{id}/recommendations")
    @Operation(summary = "List coaching recommendations for a workspace")
    public List<CareerRecommendationResponse> recommendations(@PathVariable("id") UUID workspaceId) {
        return service.listRecommendations(SecurityUtils.requirePrincipal(), workspaceId);
    }

    @PostMapping("/workspaces/{id}/roadmap/generate")
    @Operation(summary = "Generate multi-horizon roadmap and goals (deterministic + optional AI narrative)")
    @ApiResponse(
            responseCode = "200",
            description = "Action plan generated",
            content = @Content(schema = @Schema(implementation = CareerActionPlanResponse.class)))
    public CareerActionPlanResponse generateRoadmap(@PathVariable("id") UUID workspaceId) {
        return service.generateRoadmap(SecurityUtils.requirePrincipal(), workspaceId);
    }

    @GetMapping("/workspaces/{id}/roadmap")
    @Operation(summary = "Get latest generated multi-horizon roadmap action plan")
    public CareerActionPlanResponse getRoadmap(@PathVariable("id") UUID workspaceId) {
        return service.getRoadmap(SecurityUtils.requirePrincipal(), workspaceId);
    }

    @GetMapping("/workspaces/{id}/goals")
    @Operation(summary = "List career goals for a workspace")
    public List<CareerGoalResponse> listGoals(@PathVariable("id") UUID workspaceId) {
        return service.listGoals(SecurityUtils.requirePrincipal(), workspaceId);
    }

    @PutMapping("/workspaces/{id}/goals/{goalId}")
    @Operation(summary = "Update a career goal")
    public CareerGoalResponse updateGoal(
            @PathVariable("id") UUID workspaceId,
            @PathVariable("goalId") UUID goalId,
            @Valid @RequestBody UpdateCareerGoalRequest request) {
        return service.updateGoal(SecurityUtils.requirePrincipal(), workspaceId, goalId, request);
    }

    @PostMapping("/workspaces/{id}/milestones/{milestoneId}/complete")
    @Operation(summary = "Mark a milestone complete")
    public CareerMilestoneResponse completeMilestone(
            @PathVariable("id") UUID workspaceId, @PathVariable("milestoneId") UUID milestoneId) {
        return service.completeMilestone(SecurityUtils.requirePrincipal(), workspaceId, milestoneId);
    }

    @PostMapping("/workspaces/{id}/progress/refresh")
    @Operation(summary = "Refresh progress tracking and continuous coaching (deterministic + AI narrative)")
    @ApiResponse(
            responseCode = "200",
            description = "Progress refreshed",
            content = @Content(schema = @Schema(implementation = CareerCoachResponse.class)))
    public CareerCoachResponse refreshProgress(@PathVariable("id") UUID workspaceId) {
        return service.refreshProgress(SecurityUtils.requirePrincipal(), workspaceId);
    }

    @GetMapping("/workspaces/{id}/progress/history")
    @Operation(summary = "Progress history and trend snapshots")
    public CareerProgressHistoryResponse progressHistory(@PathVariable("id") UUID workspaceId) {
        return service.progressHistory(SecurityUtils.requirePrincipal(), workspaceId);
    }

    @GetMapping("/workspaces/{id}/coach")
    @Operation(summary = "Latest continuous coaching advice")
    public CareerCoachResponse coach(@PathVariable("id") UUID workspaceId) {
        return service.getCoach(SecurityUtils.requirePrincipal(), workspaceId);
    }

    @GetMapping("/workspaces/{id}/health")
    @Operation(summary = "Career health scores")
    public CareerHealthResponse health(@PathVariable("id") UUID workspaceId) {
        return service.getHealth(SecurityUtils.requirePrincipal(), workspaceId);
    }

    @GetMapping("/workspaces/{id}/momentum")
    @Operation(summary = "Career momentum and trend deltas")
    public CareerMomentumResponse momentum(@PathVariable("id") UUID workspaceId) {
        return service.getMomentum(SecurityUtils.requirePrincipal(), workspaceId);
    }
}
