package com.aijobhunter.analyticsdashboard.infrastructure;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.aijobhunter.analyticsdashboard.application.port.ApplicationAnalyticsPort;
import com.aijobhunter.analyticsdashboard.application.port.ApplicationAnalyticsPort.ApplicationDashboardSnapshot;
import com.aijobhunter.analyticsdashboard.application.port.ApplicationSnapshot;
import com.aijobhunter.analyticsdashboard.application.port.CompanyAnalyticsPort;
import com.aijobhunter.analyticsdashboard.application.port.InterviewAnalyticsPort;
import com.aijobhunter.analyticsdashboard.application.port.JobAnalyticsPort;
import com.aijobhunter.analyticsdashboard.application.port.ProfileQueryPort;
import com.aijobhunter.analyticsdashboard.application.port.ProfileSnapshot;
import com.aijobhunter.analyticsdashboard.application.port.RecruiterAnalyticsPort;
import com.aijobhunter.analyticsdashboard.application.service.AnalyticsDashboardApplicationService;
import com.aijobhunter.analyticsdashboard.infrastructure.persistence.DashboardSnapshotRepositoryAdapter;
import com.aijobhunter.analyticsdashboard.infrastructure.web.AnalyticsDashboardController;
import com.aijobhunter.common.error.GlobalExceptionHandler;
import com.aijobhunter.common.error.ProblemDetailWriter;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

@SpringBootTest(classes = AnalyticsDashboardH2IntegrationTest.TestApp.class)
@AutoConfigureMockMvc
class AnalyticsDashboardH2IntegrationTest {

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry registry) {
        registry.add(
                "spring.datasource.url",
                () -> "jdbc:h2:mem:ad;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH");
        registry.add("spring.datasource.username", () -> "sa");
        registry.add("spring.datasource.password", () -> "");
        registry.add("spring.datasource.driver-class-name", () -> "org.h2.Driver");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        registry.add("spring.flyway.enabled", () -> "false");
    }

    static final UUID PROFILE_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    static final UUID PREP_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @EntityScan(basePackages = "com.aijobhunter.analyticsdashboard.domain.model")
    @EnableJpaRepositories(basePackages = "com.aijobhunter.analyticsdashboard.infrastructure.persistence")
    @EnableMethodSecurity
    @ComponentScan(
            basePackageClasses = {
                AnalyticsDashboardApplicationService.class,
                DashboardSnapshotRepositoryAdapter.class,
                AnalyticsDashboardController.class
            },
            excludeFilters =
                    @ComponentScan.Filter(
                            type = FilterType.REGEX,
                            pattern =
                                    "com\\.aijobhunter\\.analyticsdashboard\\.infrastructure\\.(profile|job|application|interview|company|recruiter)\\..*"))
    @Import({GlobalExceptionHandler.class, ProblemDetailWriter.class})
    static class TestApp {
        @Bean
        SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
            http.csrf(AbstractHttpConfigurer::disable)
                    .authorizeHttpRequests(auth -> auth.anyRequest().authenticated());
            return http.build();
        }

        @Bean
        ObjectMapper objectMapper() {
            return new ObjectMapper().findAndRegisterModules();
        }

        @Bean
        ProfileQueryPort profileQueryPort() {
            return principal -> Optional.of(new ProfileSnapshot(PROFILE_ID, "Alex", "Engineer", 6));
        }

        @Bean
        JobAnalyticsPort jobAnalyticsPort() {
            return new JobAnalyticsPort() {
                @Override
                public long countActiveJobs(UUID tenantId) {
                    return 12;
                }

                @Override
                public long countMatchesForProfile(UUID tenantId, UUID profileId) {
                    return 4;
                }
            };
        }

        @Bean
        ApplicationAnalyticsPort applicationAnalyticsPort() {
            return new ApplicationAnalyticsPort() {
                @Override
                public ApplicationDashboardSnapshot loadDashboard(UserPrincipal principal) {
                    return new ApplicationDashboardSnapshot(
                            5,
                            Map.of("APPLIED", 2L, "INTERVIEW", 2L, "OFFER", 1L),
                            1,
                            1,
                            1,
                            0,
                            0,
                            0.4,
                            0.2,
                            4);
                }

                @Override
                public List<ApplicationSnapshot> listMyApplications(UserPrincipal principal) {
                    return List.of(new ApplicationSnapshot(
                            UUID.randomUUID(),
                            PROFILE_ID,
                            UUID.randomUUID(),
                            "OFFER",
                            UUID.randomUUID(),
                            null,
                            Instant.now(),
                            Instant.now(),
                            Instant.now().minusSeconds(3600)));
                }
            };
        }

        @Bean
        InterviewAnalyticsPort interviewAnalyticsPort() {
            return new InterviewAnalyticsPort() {
                @Override
                public List<PrepSummary> listPreps(UserPrincipal principal) {
                    return List.of(new PrepSummary(PREP_ID, PROFILE_ID, 80.0, Instant.now()));
                }

                @Override
                public ProgressPoint progress(UserPrincipal principal, UUID prepId) {
                    return new ProgressPoint(prepId, 80, 10, 5, 4, 2, 2, 1);
                }

                @Override
                public List<PracticePoint> listPractices(UserPrincipal principal, UUID prepId) {
                    return List.of(new PracticePoint(prepId, UUID.randomUUID(), 75.0, Instant.now()));
                }

                @Override
                public List<MockPoint> listMyMocks(UserPrincipal principal) {
                    return List.of(new MockPoint(
                            UUID.randomUUID(), PREP_ID, "COMPLETED", 82.0, Instant.now()));
                }

                @Override
                public LearningPoint learningProgress(UserPrincipal principal, UUID prepId) {
                    return new LearningPoint(prepId, 80, 4, 2, 50.0);
                }
            };
        }

        @Bean
        CompanyAnalyticsPort companyAnalyticsPort() {
            return new CompanyAnalyticsPort() {
                @Override
                public List<CompanySummary> listCompanies(UserPrincipal principal) {
                    return List.of(new CompanySummary(UUID.randomUUID(), "Val", true, true));
                }

                @Override
                public List<CompanySummary> listWatchlist(UserPrincipal principal) {
                    return List.of(new CompanySummary(UUID.randomUUID(), "Val", true, true));
                }
            };
        }

        @Bean
        RecruiterAnalyticsPort recruiterAnalyticsPort() {
            return new RecruiterAnalyticsPort() {
                @Override
                public RecruiterMetrics metrics(UserPrincipal principal) {
                    return new RecruiterMetrics(3, 2, 1, 1, 50.0, 8);
                }

                @Override
                public List<RecruiterSummary> listRecruiters(UserPrincipal principal) {
                    return List.of(new RecruiterSummary(
                            UUID.randomUUID(), "Jane", "ACTIVE", 50.0, true, Instant.now()));
                }
            };
        }
    }

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    RequestPostProcessor auth;

    @BeforeEach
    void setUp() {
        UserPrincipal principal = new UserPrincipal(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "ad@example.com",
                "n/a",
                true,
                Set.of("CANDIDATE", "MEMBER"));
        auth = authentication(new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
    }

    @Test
    void dashboardEndpointsAndSnapshot() throws Exception {
        mockMvc.perform(get("/api/v1/analytics-dashboard/executive").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.funnel.totalApplications").value(5))
                .andExpect(jsonPath("$.interviews.prepWorkspaces").value(1))
                .andExpect(jsonPath("$.recruiters.totalRecruiters").value(3))
                .andExpect(jsonPath("$.companies.watchlistCount").value(1));

        mockMvc.perform(get("/api/v1/analytics-dashboard/funnel").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.interview").value(2));

        mockMvc.perform(get("/api/v1/analytics-dashboard/success-rates").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.offers").value(1));

        mockMvc.perform(get("/api/v1/analytics-dashboard/export").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productivity.productivityScore").exists());

        MvcResult created = mockMvc.perform(post("/api/v1/analytics-dashboard/snapshots")
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("title", "Weekly", "snapshotType", "EXECUTIVE"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.snapshotType").value("EXECUTIVE"))
                .andReturn();

        String id = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(get("/api/v1/analytics-dashboard/snapshots").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(id));

        mockMvc.perform(get("/api/v1/analytics-dashboard/snapshots/" + id).with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.payload.funnel.totalApplications").value(5));
    }
}
