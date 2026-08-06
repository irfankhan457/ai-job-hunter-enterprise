package com.aijobhunter.analyticsdashboard.application.service;

import com.aijobhunter.analyticsdashboard.application.dto.AnalyticsDashboardDtos.ActivityBucket;
import com.aijobhunter.analyticsdashboard.application.dto.AnalyticsDashboardDtos.ActivitySeriesResponse;
import com.aijobhunter.analyticsdashboard.application.dto.AnalyticsDashboardDtos.AiUsageStatistics;
import com.aijobhunter.analyticsdashboard.application.dto.AnalyticsDashboardDtos.CompanyWatchlistSummary;
import com.aijobhunter.analyticsdashboard.application.dto.AnalyticsDashboardDtos.CreateSnapshotRequest;
import com.aijobhunter.analyticsdashboard.application.dto.AnalyticsDashboardDtos.ExecutiveDashboardResponse;
import com.aijobhunter.analyticsdashboard.application.dto.AnalyticsDashboardDtos.FunnelResponse;
import com.aijobhunter.analyticsdashboard.application.dto.AnalyticsDashboardDtos.InterviewStatsResponse;
import com.aijobhunter.analyticsdashboard.application.dto.AnalyticsDashboardDtos.LearningProgressSummary;
import com.aijobhunter.analyticsdashboard.application.dto.AnalyticsDashboardDtos.OptimizationLink;
import com.aijobhunter.analyticsdashboard.application.dto.AnalyticsDashboardDtos.ProductivityResponse;
import com.aijobhunter.analyticsdashboard.application.dto.AnalyticsDashboardDtos.ProfileBrief;
import com.aijobhunter.analyticsdashboard.application.dto.AnalyticsDashboardDtos.RecruiterActivityResponse;
import com.aijobhunter.analyticsdashboard.application.dto.AnalyticsDashboardDtos.ResumeOptimizationHistoryResponse;
import com.aijobhunter.analyticsdashboard.application.dto.AnalyticsDashboardDtos.SnapshotResponse;
import com.aijobhunter.analyticsdashboard.application.dto.AnalyticsDashboardDtos.SnapshotSummaryResponse;
import com.aijobhunter.analyticsdashboard.application.dto.AnalyticsDashboardDtos.StatusBreakdownResponse;
import com.aijobhunter.analyticsdashboard.application.dto.AnalyticsDashboardDtos.SuccessRatesResponse;
import com.aijobhunter.analyticsdashboard.application.dto.AnalyticsDashboardDtos.TrendPoint;
import com.aijobhunter.analyticsdashboard.application.port.ApplicationAnalyticsPort;
import com.aijobhunter.analyticsdashboard.application.port.ApplicationAnalyticsPort.ApplicationDashboardSnapshot;
import com.aijobhunter.analyticsdashboard.application.port.ApplicationSnapshot;
import com.aijobhunter.analyticsdashboard.application.port.CompanyAnalyticsPort;
import com.aijobhunter.analyticsdashboard.application.port.DashboardSnapshotRepositoryPort;
import com.aijobhunter.analyticsdashboard.application.port.InterviewAnalyticsPort;
import com.aijobhunter.analyticsdashboard.application.port.InterviewAnalyticsPort.LearningPoint;
import com.aijobhunter.analyticsdashboard.application.port.InterviewAnalyticsPort.MockPoint;
import com.aijobhunter.analyticsdashboard.application.port.InterviewAnalyticsPort.PracticePoint;
import com.aijobhunter.analyticsdashboard.application.port.InterviewAnalyticsPort.PrepSummary;
import com.aijobhunter.analyticsdashboard.application.port.JobAnalyticsPort;
import com.aijobhunter.analyticsdashboard.application.port.ProfileQueryPort;
import com.aijobhunter.analyticsdashboard.application.port.RecruiterAnalyticsPort;
import com.aijobhunter.analyticsdashboard.domain.model.DashboardSnapshot;
import com.aijobhunter.common.error.ApiException;
import com.aijobhunter.common.security.UserPrincipal;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.time.temporal.WeekFields;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AnalyticsDashboardApplicationService {

    private final ProfileQueryPort profileQueryPort;
    private final JobAnalyticsPort jobAnalyticsPort;
    private final ApplicationAnalyticsPort applicationAnalyticsPort;
    private final InterviewAnalyticsPort interviewAnalyticsPort;
    private final CompanyAnalyticsPort companyAnalyticsPort;
    private final RecruiterAnalyticsPort recruiterAnalyticsPort;
    private final DashboardSnapshotRepositoryPort snapshotRepository;
    private final ObjectMapper objectMapper;

    public AnalyticsDashboardApplicationService(
            ProfileQueryPort profileQueryPort,
            JobAnalyticsPort jobAnalyticsPort,
            ApplicationAnalyticsPort applicationAnalyticsPort,
            InterviewAnalyticsPort interviewAnalyticsPort,
            CompanyAnalyticsPort companyAnalyticsPort,
            RecruiterAnalyticsPort recruiterAnalyticsPort,
            DashboardSnapshotRepositoryPort snapshotRepository,
            ObjectMapper objectMapper) {
        this.profileQueryPort = profileQueryPort;
        this.jobAnalyticsPort = jobAnalyticsPort;
        this.applicationAnalyticsPort = applicationAnalyticsPort;
        this.interviewAnalyticsPort = interviewAnalyticsPort;
        this.companyAnalyticsPort = companyAnalyticsPort;
        this.recruiterAnalyticsPort = recruiterAnalyticsPort;
        this.snapshotRepository = snapshotRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional(readOnly = true)
    public ExecutiveDashboardResponse executive(UserPrincipal principal) {
        return new ExecutiveDashboardResponse(
                Instant.now(),
                profileBrief(principal),
                funnel(principal),
                statusBreakdown(principal),
                interviews(principal),
                resumeOptimization(principal),
                readinessTrend(principal),
                practiceScoreTrend(principal),
                mockInterviewTrend(principal),
                learningProgress(principal),
                recruiters(principal),
                companies(principal),
                aiUsage(principal),
                successRates(principal),
                monthlyActivity(principal),
                weeklyActivity(principal),
                productivity(principal));
    }

    @Transactional(readOnly = true)
    public FunnelResponse funnel(UserPrincipal principal) {
        ApplicationDashboardSnapshot d = applicationAnalyticsPort.loadDashboard(principal);
        Map<String, Long> c = d.countsByStatus();
        return new FunnelResponse(
                d.totalApplications(),
                c.getOrDefault("APPLIED", 0L) + c.getOrDefault("DRAFT", 0L),
                c.getOrDefault("SCREENING", 0L),
                c.getOrDefault("INTERVIEW", 0L),
                c.getOrDefault("OFFER", 0L),
                c.getOrDefault("ACCEPTED", 0L),
                c.getOrDefault("REJECTED", 0L),
                c.getOrDefault("WITHDRAWN", 0L),
                d.conversionToInterview(),
                d.conversionToOffer());
    }

    @Transactional(readOnly = true)
    public StatusBreakdownResponse statusBreakdown(UserPrincipal principal) {
        ApplicationDashboardSnapshot d = applicationAnalyticsPort.loadDashboard(principal);
        return new StatusBreakdownResponse(d.countsByStatus(), d.totalApplications());
    }

    @Transactional(readOnly = true)
    public InterviewStatsResponse interviews(UserPrincipal principal) {
        ApplicationDashboardSnapshot d = applicationAnalyticsPort.loadDashboard(principal);
        List<PrepSummary> preps = interviewAnalyticsPort.listPreps(principal);
        List<MockPoint> mocks = interviewAnalyticsPort.listMyMocks(principal);
        long mocksCompleted = mocks.stream().filter(m -> "COMPLETED".equalsIgnoreCase(m.status())).count();
        double avgReadiness = preps.isEmpty()
                ? 0
                : preps.stream().mapToDouble(PrepSummary::readinessScore).average().orElse(0);
        double avgMock = mocks.stream()
                .filter(m -> m.overallScore() != null)
                .mapToDouble(MockPoint::overallScore)
                .average()
                .orElse(0);
        return new InterviewStatsResponse(
                preps.size(),
                d.upcomingInterviews(),
                mocks.size(),
                mocksCompleted,
                round(avgReadiness),
                round(avgMock));
    }

    @Transactional(readOnly = true)
    public ResumeOptimizationHistoryResponse resumeOptimization(UserPrincipal principal) {
        List<ApplicationSnapshot> apps = applicationAnalyticsPort.listMyApplications(principal);
        List<OptimizationLink> links = apps.stream()
                .filter(a -> a.resumeOptimizationId() != null)
                .map(a -> new OptimizationLink(
                        a.id(), a.resumeOptimizationId(), a.status(), a.updatedAt()))
                .toList();
        long withOpt = links.size();
        long without = apps.size() - withOpt;
        double coverage = apps.isEmpty() ? 0 : round(withOpt * 1.0 / apps.size());
        return new ResumeOptimizationHistoryResponse(withOpt, without, coverage, links);
    }

    @Transactional(readOnly = true)
    public List<TrendPoint> readinessTrend(UserPrincipal principal) {
        List<PrepSummary> preps = interviewAnalyticsPort.listPreps(principal);
        return preps.stream()
                .sorted(Comparator.comparing(PrepSummary::updatedAt, Comparator.nullsLast(Comparator.naturalOrder())))
                .map(p -> new TrendPoint(
                        "prep",
                        p.readinessScore(),
                        p.updatedAt(),
                        p.prepId()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TrendPoint> practiceScoreTrend(UserPrincipal principal) {
        List<TrendPoint> points = new ArrayList<>();
        for (PrepSummary prep : interviewAnalyticsPort.listPreps(principal)) {
            for (PracticePoint p : interviewAnalyticsPort.listPractices(principal, prep.prepId())) {
                if (p.overallScore() != null) {
                    points.add(new TrendPoint(
                            "practice", p.overallScore(), p.evaluatedAt(), p.practiceId()));
                }
            }
        }
        points.sort(Comparator.comparing(TrendPoint::at, Comparator.nullsLast(Comparator.naturalOrder())));
        return points;
    }

    @Transactional(readOnly = true)
    public List<TrendPoint> mockInterviewTrend(UserPrincipal principal) {
        return interviewAnalyticsPort.listMyMocks(principal).stream()
                .filter(m -> m.overallScore() != null)
                .sorted(Comparator.comparing(MockPoint::completedAt, Comparator.nullsLast(Comparator.naturalOrder())))
                .map(m -> new TrendPoint("mock", m.overallScore(), m.completedAt(), m.sessionId()))
                .toList();
    }

    @Transactional(readOnly = true)
    public LearningProgressSummary learningProgress(UserPrincipal principal) {
        List<PrepSummary> preps = interviewAnalyticsPort.listPreps(principal);
        int items = 0;
        int done = 0;
        double completionSum = 0;
        double readinessSum = 0;
        int counted = 0;
        for (PrepSummary prep : preps) {
            try {
                LearningPoint lp = interviewAnalyticsPort.learningProgress(principal, prep.prepId());
                items += lp.learningItemCount();
                done += lp.learningDoneCount();
                completionSum += lp.learningCompletionPct();
                readinessSum += lp.readinessScore();
                counted++;
            } catch (Exception ignored) {
                // prep without learning plan yet
            }
        }
        return new LearningProgressSummary(
                preps.size(),
                items,
                done,
                counted == 0 ? 0 : round(completionSum / counted),
                counted == 0 ? 0 : round(readinessSum / counted));
    }

    @Transactional(readOnly = true)
    public RecruiterActivityResponse recruiters(UserPrincipal principal) {
        var m = recruiterAnalyticsPort.metrics(principal);
        return new RecruiterActivityResponse(
                m.totalRecruiters(),
                m.activeRecruiters(),
                m.favorites(),
                m.openFollowUps(),
                m.averageRelationshipScore(),
                m.totalCommunications());
    }

    @Transactional(readOnly = true)
    public CompanyWatchlistSummary companies(UserPrincipal principal) {
        var all = companyAnalyticsPort.listCompanies(principal);
        var watch = companyAnalyticsPort.listWatchlist(principal);
        long ai = all.stream().filter(CompanyAnalyticsPort.CompanySummary::hasAiSummary).count();
        return new CompanyWatchlistSummary(all.size(), watch.size(), ai);
    }

    @Transactional(readOnly = true)
    public AiUsageStatistics aiUsage(UserPrincipal principal) {
        long companyAi = companyAnalyticsPort.listCompanies(principal).stream()
                .filter(CompanyAnalyticsPort.CompanySummary::hasAiSummary)
                .count();
        long recruiterAi = recruiterAnalyticsPort.listRecruiters(principal).stream()
                .filter(RecruiterAnalyticsPort.RecruiterSummary::hasAiSummary)
                .count();
        List<PrepSummary> preps = interviewAnalyticsPort.listPreps(principal);
        long prepsReady = preps.stream().filter(p -> p.readinessScore() > 0).count();
        long practices = 0;
        for (PrepSummary p : preps) {
            practices += interviewAnalyticsPort.listPractices(principal, p.prepId()).size();
        }
        long mocksScored = interviewAnalyticsPort.listMyMocks(principal).stream()
                .filter(m -> m.overallScore() != null)
                .count();
        long total = companyAi + recruiterAi + prepsReady + practices + mocksScored;
        return new AiUsageStatistics(companyAi, recruiterAi, prepsReady, practices, mocksScored, total);
    }

    @Transactional(readOnly = true)
    public SuccessRatesResponse successRates(UserPrincipal principal) {
        ApplicationDashboardSnapshot d = applicationAnalyticsPort.loadDashboard(principal);
        long total = d.totalApplications();
        long offers = d.offers();
        long rejections = d.rejections();
        long interviewish = d.countsByStatus().getOrDefault("INTERVIEW", 0L)
                + d.countsByStatus().getOrDefault("OFFER", 0L)
                + d.countsByStatus().getOrDefault("ACCEPTED", 0L);
        double responseRate = total == 0 ? 0 : round((interviewish + rejections) * 1.0 / total);
        double offerRatio = total == 0 ? 0 : round(offers * 1.0 / total);
        double successRate = total == 0
                ? 0
                : round((d.countsByStatus().getOrDefault("ACCEPTED", 0L) + offers) * 1.0 / total);
        return new SuccessRatesResponse(successRate, responseRate, offerRatio, offers, rejections, total);
    }

    @Transactional(readOnly = true)
    public ActivitySeriesResponse monthlyActivity(UserPrincipal principal) {
        return activitySeries(principal, "MONTHLY");
    }

    @Transactional(readOnly = true)
    public ActivitySeriesResponse weeklyActivity(UserPrincipal principal) {
        return activitySeries(principal, "WEEKLY");
    }

    @Transactional(readOnly = true)
    public ProductivityResponse productivity(UserPrincipal principal) {
        ApplicationDashboardSnapshot d = applicationAnalyticsPort.loadDashboard(principal);
        var recruiters = recruiterAnalyticsPort.metrics(principal);
        var companies = companyAnalyticsPort.listWatchlist(principal);
        long preps = interviewAnalyticsPort.listPreps(principal).size();
        long activeJobs = jobAnalyticsPort.countActiveJobs(principal.getTenantId());
        long matches = profileQueryPort
                .findMyProfile(principal)
                .map(p -> jobAnalyticsPort.countMatchesForProfile(principal.getTenantId(), p.id()))
                .orElse(0L);
        // Simple weighted score 0-100 (includes job intelligence signals)
        double score = Math.min(
                100,
                d.activePipeline() * 5
                        + preps * 8
                        + recruiters.openFollowUps() * 3
                        + companies.size() * 2
                        + d.upcomingInterviews() * 10
                        + Math.min(20, activeJobs)
                        + Math.min(15, matches));
        return new ProductivityResponse(
                d.activePipeline(),
                d.openFollowUps(),
                recruiters.openFollowUps(),
                d.upcomingInterviews(),
                companies.size(),
                preps,
                round(score));
    }

    @Transactional(readOnly = true)
    public ExecutiveDashboardResponse export(UserPrincipal principal) {
        return executive(principal);
    }

    @Transactional
    public SnapshotResponse createSnapshot(UserPrincipal principal, CreateSnapshotRequest request) {
        ExecutiveDashboardResponse payload = executive(principal);
        String type = request == null || request.snapshotType() == null || request.snapshotType().isBlank()
                ? "EXECUTIVE"
                : request.snapshotType().trim();
        String title = request == null || request.title() == null || request.title().isBlank()
                ? "Dashboard snapshot " + Instant.now()
                : request.title().trim();
        String json;
        try {
            json = objectMapper.writeValueAsString(payload);
        } catch (Exception e) {
            throw ApiException.badRequest("Failed to serialize dashboard export");
        }
        Instant to = Instant.now();
        Instant from = to.minus(30, ChronoUnit.DAYS);
        DashboardSnapshot snap = new DashboardSnapshot(
                UUID.randomUUID(),
                principal.getTenantId(),
                principal.getUserId(),
                type,
                title,
                json,
                from,
                to);
        DashboardSnapshot saved = snapshotRepository.save(snap);
        return toSnapshotResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<SnapshotSummaryResponse> listSnapshots(UserPrincipal principal) {
        return snapshotRepository.listByOwner(principal.getTenantId(), principal.getUserId()).stream()
                .map(s -> new SnapshotSummaryResponse(
                        s.getId(),
                        s.getSnapshotType(),
                        s.getTitle(),
                        s.getCreatedAt(),
                        s.getPeriodFrom(),
                        s.getPeriodTo()))
                .toList();
    }

    @Transactional(readOnly = true)
    public SnapshotResponse getSnapshot(UserPrincipal principal, UUID snapshotId) {
        DashboardSnapshot s = snapshotRepository
                .findById(principal.getTenantId(), snapshotId)
                .orElseThrow(() -> ApiException.notFound("Snapshot not found: " + snapshotId));
        s.assertOwnedBy(principal.getUserId());
        return toSnapshotResponse(s);
    }

    private SnapshotResponse toSnapshotResponse(DashboardSnapshot s) {
        Object payload;
        try {
            payload = objectMapper.readValue(s.getPayloadJson(), Object.class);
        } catch (Exception e) {
            payload = s.getPayloadJson();
        }
        return new SnapshotResponse(
                s.getId(),
                s.getSnapshotType(),
                s.getTitle(),
                payload,
                s.getPeriodFrom(),
                s.getPeriodTo(),
                s.getCreatedAt());
    }

    private ProfileBrief profileBrief(UserPrincipal principal) {
        return profileQueryPort
                .findMyProfile(principal)
                .map(p -> new ProfileBrief(p.id(), p.displayName(), p.headline()))
                .orElse(new ProfileBrief(null, null, null));
    }

    private ActivitySeriesResponse activitySeries(UserPrincipal principal, String granularity) {
        List<ApplicationSnapshot> apps = applicationAnalyticsPort.listMyApplications(principal);
        Map<String, Long> appBuckets = new LinkedHashMap<>();
        for (ApplicationSnapshot a : apps) {
            Instant ts = a.updatedAt() != null ? a.updatedAt() : a.createdAt();
            if (ts == null) {
                continue;
            }
            String key = bucketKey(ts, granularity);
            appBuckets.merge(key, 1L, Long::sum);
        }
        Map<String, Long> interviewBuckets = new LinkedHashMap<>();
        for (MockPoint m : interviewAnalyticsPort.listMyMocks(principal)) {
            Instant ts = m.completedAt();
            if (ts == null) {
                continue;
            }
            interviewBuckets.merge(bucketKey(ts, granularity), 1L, Long::sum);
        }
        // Recruiter communications approximated via total/list size distributed by recruiter updatedAt
        Map<String, Long> commBuckets = new LinkedHashMap<>();
        for (var r : recruiterAnalyticsPort.listRecruiters(principal)) {
            if (r.updatedAt() != null) {
                commBuckets.merge(bucketKey(r.updatedAt(), granularity), 1L, Long::sum);
            }
        }
        // Union keys
        List<String> keys = new ArrayList<>();
        keys.addAll(appBuckets.keySet());
        for (String k : interviewBuckets.keySet()) {
            if (!keys.contains(k)) {
                keys.add(k);
            }
        }
        for (String k : commBuckets.keySet()) {
            if (!keys.contains(k)) {
                keys.add(k);
            }
        }
        keys.sort(Comparator.naturalOrder());
        List<ActivityBucket> buckets = keys.stream()
                .map(k -> new ActivityBucket(
                        k,
                        appBuckets.getOrDefault(k, 0L),
                        interviewBuckets.getOrDefault(k, 0L),
                        commBuckets.getOrDefault(k, 0L)))
                .toList();
        return new ActivitySeriesResponse(granularity, buckets);
    }

    private static String bucketKey(Instant instant, String granularity) {
        LocalDate d = LocalDate.ofInstant(instant, ZoneOffset.UTC);
        if ("WEEKLY".equalsIgnoreCase(granularity)) {
            WeekFields wf = WeekFields.of(Locale.UK);
            int week = d.get(wf.weekOfWeekBasedYear());
            int year = d.get(wf.weekBasedYear());
            return String.format("%04d-W%02d", year, week);
        }
        return String.format("%04d-%02d", d.getYear(), d.getMonthValue());
    }

    private static double round(double v) {
        return Math.round(v * 1000.0) / 1000.0;
    }
}
