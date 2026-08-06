package com.aijobhunter.analyticsdashboard.infrastructure.web;

import com.aijobhunter.analyticsdashboard.application.dto.AnalyticsDashboardDtos.ActivitySeriesResponse;
import com.aijobhunter.analyticsdashboard.application.dto.AnalyticsDashboardDtos.AiUsageStatistics;
import com.aijobhunter.analyticsdashboard.application.dto.AnalyticsDashboardDtos.CompanyWatchlistSummary;
import com.aijobhunter.analyticsdashboard.application.dto.AnalyticsDashboardDtos.CreateSnapshotRequest;
import com.aijobhunter.analyticsdashboard.application.dto.AnalyticsDashboardDtos.ExecutiveDashboardResponse;
import com.aijobhunter.analyticsdashboard.application.dto.AnalyticsDashboardDtos.FunnelResponse;
import com.aijobhunter.analyticsdashboard.application.dto.AnalyticsDashboardDtos.InterviewStatsResponse;
import com.aijobhunter.analyticsdashboard.application.dto.AnalyticsDashboardDtos.LearningProgressSummary;
import com.aijobhunter.analyticsdashboard.application.dto.AnalyticsDashboardDtos.ProductivityResponse;
import com.aijobhunter.analyticsdashboard.application.dto.AnalyticsDashboardDtos.RecruiterActivityResponse;
import com.aijobhunter.analyticsdashboard.application.dto.AnalyticsDashboardDtos.ResumeOptimizationHistoryResponse;
import com.aijobhunter.analyticsdashboard.application.dto.AnalyticsDashboardDtos.SnapshotResponse;
import com.aijobhunter.analyticsdashboard.application.dto.AnalyticsDashboardDtos.SnapshotSummaryResponse;
import com.aijobhunter.analyticsdashboard.application.dto.AnalyticsDashboardDtos.StatusBreakdownResponse;
import com.aijobhunter.analyticsdashboard.application.dto.AnalyticsDashboardDtos.SuccessRatesResponse;
import com.aijobhunter.analyticsdashboard.application.dto.AnalyticsDashboardDtos.TrendPoint;
import com.aijobhunter.analyticsdashboard.application.service.AnalyticsDashboardApplicationService;
import com.aijobhunter.common.security.Roles;
import com.aijobhunter.common.security.SecurityUtils;
import com.aijobhunter.common.web.ApiPaths;
import io.swagger.v3.oas.annotations.Operation;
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
@RequestMapping(ApiPaths.API_V1 + "/analytics-dashboard")
@Tag(name = "Analytics Dashboard", description = "Cross-BC analytics aggregated via ACL ports")
@PreAuthorize(Roles.HAS_ORG_MEMBER)
public class AnalyticsDashboardController {

    private final AnalyticsDashboardApplicationService service;

    public AnalyticsDashboardController(AnalyticsDashboardApplicationService service) {
        this.service = service;
    }

    @GetMapping("/executive")
    @Operation(summary = "Executive dashboard (all sections)")
    public ExecutiveDashboardResponse executive() {
        return service.executive(SecurityUtils.requirePrincipal());
    }

    @GetMapping("/funnel")
    @Operation(summary = "Application funnel")
    public FunnelResponse funnel() {
        return service.funnel(SecurityUtils.requirePrincipal());
    }

    @GetMapping("/status-breakdown")
    @Operation(summary = "Application status breakdown")
    public StatusBreakdownResponse statusBreakdown() {
        return service.statusBreakdown(SecurityUtils.requirePrincipal());
    }

    @GetMapping("/interviews")
    @Operation(summary = "Interview statistics")
    public InterviewStatsResponse interviews() {
        return service.interviews(SecurityUtils.requirePrincipal());
    }

    @GetMapping("/resume-optimization")
    @Operation(summary = "Resume optimization history (from applications with linked optimizations)")
    public ResumeOptimizationHistoryResponse resumeOptimization() {
        return service.resumeOptimization(SecurityUtils.requirePrincipal());
    }

    @GetMapping("/readiness-trend")
    @Operation(summary = "Interview readiness trend")
    public List<TrendPoint> readinessTrend() {
        return service.readinessTrend(SecurityUtils.requirePrincipal());
    }

    @GetMapping("/practice-trend")
    @Operation(summary = "Practice score trend")
    public List<TrendPoint> practiceTrend() {
        return service.practiceScoreTrend(SecurityUtils.requirePrincipal());
    }

    @GetMapping("/mock-trend")
    @Operation(summary = "Mock interview score trend")
    public List<TrendPoint> mockTrend() {
        return service.mockInterviewTrend(SecurityUtils.requirePrincipal());
    }

    @GetMapping("/learning-progress")
    @Operation(summary = "Learning progress summary")
    public LearningProgressSummary learningProgress() {
        return service.learningProgress(SecurityUtils.requirePrincipal());
    }

    @GetMapping("/recruiters")
    @Operation(summary = "Recruiter activity summary")
    public RecruiterActivityResponse recruiters() {
        return service.recruiters(SecurityUtils.requirePrincipal());
    }

    @GetMapping("/companies")
    @Operation(summary = "Company watchlist summary")
    public CompanyWatchlistSummary companies() {
        return service.companies(SecurityUtils.requirePrincipal());
    }

    @GetMapping("/ai-usage")
    @Operation(summary = "AI usage statistics (derived from BC AI outputs)")
    public AiUsageStatistics aiUsage() {
        return service.aiUsage(SecurityUtils.requirePrincipal());
    }

    @GetMapping("/success-rates")
    @Operation(summary = "Success rate, response rate, offer ratio")
    public SuccessRatesResponse successRates() {
        return service.successRates(SecurityUtils.requirePrincipal());
    }

    @GetMapping("/activity/monthly")
    @Operation(summary = "Monthly activity series")
    public ActivitySeriesResponse monthlyActivity() {
        return service.monthlyActivity(SecurityUtils.requirePrincipal());
    }

    @GetMapping("/activity/weekly")
    @Operation(summary = "Weekly activity series")
    public ActivitySeriesResponse weeklyActivity() {
        return service.weeklyActivity(SecurityUtils.requirePrincipal());
    }

    @GetMapping("/productivity")
    @Operation(summary = "Personal productivity indicators")
    public ProductivityResponse productivity() {
        return service.productivity(SecurityUtils.requirePrincipal());
    }

    @GetMapping("/export")
    @Operation(summary = "Export full dashboard as JSON payload")
    public ExecutiveDashboardResponse export() {
        return service.export(SecurityUtils.requirePrincipal());
    }

    @PostMapping("/snapshots")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Persist a dashboard snapshot")
    public SnapshotResponse createSnapshot(@Valid @RequestBody(required = false) CreateSnapshotRequest request) {
        return service.createSnapshot(
                SecurityUtils.requirePrincipal(), request == null ? new CreateSnapshotRequest(null, null) : request);
    }

    @GetMapping("/snapshots")
    @Operation(summary = "List dashboard snapshot history")
    public List<SnapshotSummaryResponse> listSnapshots() {
        return service.listSnapshots(SecurityUtils.requirePrincipal());
    }

    @GetMapping("/snapshots/{snapshotId}")
    @Operation(summary = "Get a stored dashboard snapshot")
    public SnapshotResponse getSnapshot(@PathVariable UUID snapshotId) {
        return service.getSnapshot(SecurityUtils.requirePrincipal(), snapshotId);
    }
}
