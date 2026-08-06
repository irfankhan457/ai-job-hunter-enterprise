package com.aijobhunter.analyticsdashboard.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

import com.aijobhunter.analyticsdashboard.application.dto.AnalyticsDashboardDtos.CreateSnapshotRequest;
import com.aijobhunter.analyticsdashboard.application.port.ApplicationAnalyticsPort;
import com.aijobhunter.analyticsdashboard.application.port.ApplicationAnalyticsPort.ApplicationDashboardSnapshot;
import com.aijobhunter.analyticsdashboard.application.port.ApplicationSnapshot;
import com.aijobhunter.analyticsdashboard.application.port.CompanyAnalyticsPort;
import com.aijobhunter.analyticsdashboard.application.port.DashboardSnapshotRepositoryPort;
import com.aijobhunter.analyticsdashboard.application.port.InterviewAnalyticsPort;
import com.aijobhunter.analyticsdashboard.application.port.JobAnalyticsPort;
import com.aijobhunter.analyticsdashboard.application.port.ProfileQueryPort;
import com.aijobhunter.analyticsdashboard.application.port.ProfileSnapshot;
import com.aijobhunter.analyticsdashboard.application.port.RecruiterAnalyticsPort;
import com.aijobhunter.analyticsdashboard.domain.model.DashboardSnapshot;
import com.aijobhunter.common.security.UserPrincipal;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AnalyticsDashboardApplicationServiceTest {

    @Mock
    ProfileQueryPort profileQueryPort;

    @Mock
    JobAnalyticsPort jobAnalyticsPort;

    @Mock
    ApplicationAnalyticsPort applicationAnalyticsPort;

    @Mock
    InterviewAnalyticsPort interviewAnalyticsPort;

    @Mock
    CompanyAnalyticsPort companyAnalyticsPort;

    @Mock
    RecruiterAnalyticsPort recruiterAnalyticsPort;

    @Mock
    DashboardSnapshotRepositoryPort snapshotRepository;

    AnalyticsDashboardApplicationService service;
    UserPrincipal principal;
    UUID tenantId;
    UUID userId;
    UUID profileId;

    @BeforeEach
    void setUp() {
        tenantId = UUID.randomUUID();
        userId = UUID.randomUUID();
        profileId = UUID.randomUUID();
        principal = new UserPrincipal(userId, tenantId, "a@example.com", "n/a", true, Set.of("MEMBER"));
        service = new AnalyticsDashboardApplicationService(
                profileQueryPort,
                jobAnalyticsPort,
                applicationAnalyticsPort,
                interviewAnalyticsPort,
                companyAnalyticsPort,
                recruiterAnalyticsPort,
                snapshotRepository,
                new ObjectMapper().findAndRegisterModules());
        stubBasePorts();
    }

    private void stubBasePorts() {
        lenient()
                .when(profileQueryPort.findMyProfile(principal))
                .thenReturn(Optional.of(new ProfileSnapshot(profileId, "Alex", "Engineer", 5)));
        lenient()
                .when(applicationAnalyticsPort.loadDashboard(principal))
                .thenReturn(new ApplicationDashboardSnapshot(
                        10,
                        Map.of(
                                "APPLIED",
                                4L,
                                "SCREENING",
                                2L,
                                "INTERVIEW",
                                2L,
                                "OFFER",
                                1L,
                                "REJECTED",
                                1L,
                                "ACCEPTED",
                                0L,
                                "WITHDRAWN",
                                0L),
                        3,
                        2,
                        1,
                        1,
                        0,
                        0.3,
                        0.1,
                        8));
        lenient()
                .when(applicationAnalyticsPort.listMyApplications(principal))
                .thenReturn(List.of(new ApplicationSnapshot(
                        UUID.randomUUID(),
                        profileId,
                        UUID.randomUUID(),
                        "INTERVIEW",
                        UUID.randomUUID(),
                        null,
                        Instant.now(),
                        Instant.now(),
                        Instant.now().minusSeconds(86400))));
        lenient()
                .when(interviewAnalyticsPort.listPreps(principal))
                .thenReturn(List.of(new InterviewAnalyticsPort.PrepSummary(
                        UUID.randomUUID(), profileId, 72.5, Instant.now())));
        lenient().when(interviewAnalyticsPort.listPractices(any(), any())).thenReturn(List.of());
        lenient().when(interviewAnalyticsPort.listMyMocks(principal)).thenReturn(List.of());
        lenient()
                .when(interviewAnalyticsPort.learningProgress(any(), any()))
                .thenReturn(new InterviewAnalyticsPort.LearningPoint(UUID.randomUUID(), 72.5, 5, 2, 40.0));
        lenient()
                .when(companyAnalyticsPort.listCompanies(principal))
                .thenReturn(List.of(new CompanyAnalyticsPort.CompanySummary(
                        UUID.randomUUID(), "Val", false, true)));
        lenient()
                .when(companyAnalyticsPort.listWatchlist(principal))
                .thenReturn(List.of(new CompanyAnalyticsPort.CompanySummary(
                        UUID.randomUUID(), "Val", true, false)));
        lenient()
                .when(recruiterAnalyticsPort.metrics(principal))
                .thenReturn(new RecruiterAnalyticsPort.RecruiterMetrics(5, 3, 1, 2, 44.0, 12));
        lenient().when(recruiterAnalyticsPort.listRecruiters(principal)).thenReturn(List.of());
        lenient().when(jobAnalyticsPort.countActiveJobs(tenantId)).thenReturn(20L);
        lenient().when(jobAnalyticsPort.countMatchesForProfile(tenantId, profileId)).thenReturn(7L);
    }

    @Test
    void executiveAggregatesSections() {
        var exec = service.executive(principal);
        assertNotNull(exec.generatedAt());
        assertEquals(profileId, exec.profile().profileId());
        assertEquals(10, exec.funnel().totalApplications());
        assertEquals(2, exec.funnel().interview());
        assertEquals(1, exec.interviews().prepWorkspaces());
        assertEquals(1, exec.resumeOptimization().applicationsWithOptimization());
        assertEquals(5, exec.recruiters().totalRecruiters());
        assertEquals(1, exec.companies().watchlistCount());
        assertTrue(exec.successRates().offerRatio() > 0);
        assertTrue(exec.productivity().productivityScore() > 0);
    }

    @Test
    void funnelAndStatus() {
        assertEquals(10, service.funnel(principal).totalApplications());
        assertEquals(10, service.statusBreakdown(principal).total());
    }

    @Test
    void createSnapshotPersists() {
        when(snapshotRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        var snap = service.createSnapshot(principal, new CreateSnapshotRequest("Weekly", "EXECUTIVE"));
        assertEquals("EXECUTIVE", snap.snapshotType());
        assertEquals("Weekly", snap.title());
        assertNotNull(snap.payload());
    }
}
