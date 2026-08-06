package com.aijobhunter.aicareercoach.infrastructure.web;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.aijobhunter.aicareercoach.application.mapper.CareerCoachMapper;
import com.aijobhunter.aicareercoach.application.pipeline.CareerCoachingEngine;
import com.aijobhunter.aicareercoach.application.pipeline.CareerGoalEngine;
import com.aijobhunter.aicareercoach.application.pipeline.CareerProgressEngine;
import com.aijobhunter.aicareercoach.application.pipeline.CareerRoadmapEngine;
import com.aijobhunter.aicareercoach.application.port.acl.AnalyticsDashboardQueryPort;
import com.aijobhunter.aicareercoach.application.port.acl.AnalyticsDashboardSnapshot;
import com.aijobhunter.aicareercoach.application.port.acl.CandidateIntelligenceQueryPort;
import com.aijobhunter.aicareercoach.application.port.acl.CandidateIntelligenceSnapshot;
import com.aijobhunter.aicareercoach.application.port.acl.CareerCoachAIPort;
import com.aijobhunter.aicareercoach.application.port.acl.InterviewIntelligenceQueryPort;
import com.aijobhunter.aicareercoach.application.port.acl.InterviewPrepSnapshot;
import com.aijobhunter.aicareercoach.application.port.acl.JobQueryPort;
import com.aijobhunter.aicareercoach.application.port.acl.JobSnapshot;
import com.aijobhunter.aicareercoach.application.port.acl.ProfileQueryPort;
import com.aijobhunter.aicareercoach.application.port.acl.ProfileSnapshot;
import com.aijobhunter.aicareercoach.application.service.CareerCoachApplicationService;
import com.aijobhunter.aicareercoach.infrastructure.persistence.CareerActionItemRepositoryAdapter;
import com.aijobhunter.aicareercoach.infrastructure.persistence.CareerAiAuditRepositoryAdapter;
import com.aijobhunter.aicareercoach.infrastructure.persistence.CareerCoachWorkspaceRepositoryAdapter;
import com.aijobhunter.aicareercoach.infrastructure.persistence.CareerGoalRepositoryAdapter;
import com.aijobhunter.aicareercoach.infrastructure.persistence.CareerMilestoneRepositoryAdapter;
import com.aijobhunter.aicareercoach.infrastructure.persistence.CareerProgressRepositoryAdapter;
import com.aijobhunter.aicareercoach.infrastructure.persistence.CareerRecommendationRepositoryAdapter;
import com.aijobhunter.aicareercoach.infrastructure.persistence.CareerRoadmapRepositoryAdapter;
import com.aijobhunter.common.ddd.DomainEventPublisher;
import com.aijobhunter.common.error.GlobalExceptionHandler;
import com.aijobhunter.common.error.ProblemDetailWriter;
import com.aijobhunter.common.security.UserPrincipal;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

@SpringBootTest(classes = CareerCoachApiH2IntegrationTest.TestApp.class)
@AutoConfigureMockMvc
@TestPropertySource(
        properties = {
            "spring.application.name=ai-career-coach-api-h2",
            "spring.main.allow-bean-definition-overriding=true"
        })
class CareerCoachApiH2IntegrationTest {

    static final UUID PROFILE_ID = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry registry) {
        registry.add(
                "spring.datasource.url",
                () -> "jdbc:h2:mem:ccapi;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH");
        registry.add("spring.datasource.username", () -> "sa");
        registry.add("spring.datasource.password", () -> "");
        registry.add("spring.datasource.driver-class-name", () -> "org.h2.Driver");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        registry.add("spring.flyway.enabled", () -> "false");
    }

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @EntityScan(basePackages = "com.aijobhunter.aicareercoach.domain.model")
    @EnableJpaRepositories(basePackages = "com.aijobhunter.aicareercoach.infrastructure.persistence")
    @EnableMethodSecurity
    @ComponentScan(
            basePackageClasses = {
                CareerCoachApplicationService.class,
                CareerCoachMapper.class,
                CareerCoachingEngine.class,
                CareerRoadmapEngine.class,
                CareerGoalEngine.class,
                CareerProgressEngine.class,
                CareerCoachController.class,
                CareerCoachWorkspaceRepositoryAdapter.class,
                CareerGoalRepositoryAdapter.class,
                CareerRoadmapRepositoryAdapter.class,
                CareerMilestoneRepositoryAdapter.class,
                CareerRecommendationRepositoryAdapter.class,
                CareerActionItemRepositoryAdapter.class,
                CareerProgressRepositoryAdapter.class,
                CareerAiAuditRepositoryAdapter.class
            },
            excludeFilters = {
                @ComponentScan.Filter(
                        type = FilterType.REGEX,
                        pattern =
                                "com\\.aijobhunter\\.aicareercoach\\.infrastructure\\.(profile|candidate|job|interview|analytics|ai)\\..*"),
                @ComponentScan.Filter(
                        type = FilterType.REGEX, pattern = ".*H2IntegrationTest(\\$.*)?")
            })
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
        DomainEventPublisher domainEventPublisher() {
            return event -> {
                // no-op for isolated H2 API tests
            };
        }

        @Bean
        ProfileQueryPort profileQueryPort() {
            return new ProfileQueryPort() {
                @Override
                public Optional<ProfileSnapshot> findProfile(UserPrincipal principal, UUID profileId) {
                    return profileId.equals(PROFILE_ID)
                            ? Optional.of(new ProfileSnapshot(
                                    PROFILE_ID, "Alex", "Engineer", 6, List.of("Java", "Spring")))
                            : Optional.empty();
                }

                @Override
                public Optional<ProfileSnapshot> findMyProfile(UserPrincipal principal) {
                    return Optional.of(new ProfileSnapshot(
                            PROFILE_ID, "Alex", "Engineer", 6, List.of("Java", "Spring")));
                }
            };
        }

        @Bean
        CandidateIntelligenceQueryPort candidateIntelligenceQueryPort() {
            return (principal, profileId) -> Optional.of(new CandidateIntelligenceSnapshot(
                    UUID.randomUUID(),
                    profileId,
                    "BACKEND",
                    "SENIOR",
                    78.0,
                    List.of("kubernetes"),
                    List.of("Java backend")));
        }

        @Bean
        JobQueryPort jobQueryPort() {
            return new JobQueryPort() {
                @Override
                public Optional<JobSnapshot> findJob(UUID tenantId, UUID jobId) {
                    return Optional.empty();
                }

                @Override
                public long countActiveJobs(UUID tenantId) {
                    return 9;
                }
            };
        }

        @Bean
        InterviewIntelligenceQueryPort interviewIntelligenceQueryPort() {
            return new InterviewIntelligenceQueryPort() {
                @Override
                public List<InterviewPrepSnapshot> listMyPreps(UserPrincipal principal) {
                    return List.of(new InterviewPrepSnapshot(
                            UUID.randomUUID(), PROFILE_ID, UUID.randomUUID(), 66.0, "READY"));
                }

                @Override
                public double averageReadiness(UserPrincipal principal) {
                    return 66.0;
                }
            };
        }

        @Bean
        AnalyticsDashboardQueryPort analyticsDashboardQueryPort() {
            return principal -> Optional.of(new AnalyticsDashboardSnapshot(4, 0.25, 0.1, 48.0));
        }

        @Bean
        CareerCoachAIPort careerCoachAIPort() {
            return new CareerCoachAIPort() {
                @Override
                public AnalysisEnrichment enrichAnalysis(String deterministicAnalysisJson) {
                    return new AnalysisEnrichment(
                            Optional.of("AI enriched coaching summary"),
                            Optional.of("AI explanation of strengths and gaps"),
                            0.8,
                            "stub",
                            "career.coach.analysis",
                            "1.0.0",
                            "h2-req-1",
                            12,
                            "ai.enrich provider=stub");
                }

                @Override
                public RoadmapEnrichment enrichRoadmap(String deterministicRoadmapJson) {
                    return new RoadmapEnrichment(
                            Optional.of("AI roadmap motivation"),
                            Optional.of("AI sequencing explanation"),
                            List.of("AI milestone description"),
                            0.8,
                            "stub",
                            "career.coach.roadmap",
                            "1.0.0",
                            "h2-rm-1",
                            18,
                            "ai.roadmap.enrich provider=stub");
                }

                @Override
                public ProgressEnrichment enrichProgress(String deterministicProgressJson) {
                    return new ProgressEnrichment(
                            Optional.of("AI progress narrative"),
                            Optional.of("AI progress motivation"),
                            Optional.of("AI encouragement"),
                            Optional.of("AI progress explanation"),
                            "stub",
                            "career.coach.progress",
                            "1.0.0",
                            "h2-pg-1",
                            15,
                            "ai.progress.enrich provider=stub");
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
                "coach@example.com",
                "n/a",
                true,
                Set.of("CANDIDATE", "MEMBER"));
        auth = authentication(new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
    }

    @Test
    void workspaceLifecycleDashboardAndAnalysis() throws Exception {
        String createBody = objectMapper.writeValueAsString(Map.of(
                "title", "Staff Path",
                "profileId", PROFILE_ID.toString(),
                "horizon", "ONE_YEAR",
                "targetRoles", List.of("Staff Engineer"),
                "initialGoal",
                        Map.of("title", "Reach staff level", "status", "OPEN", "targetRole", "Staff Engineer"),
                "roadmapTitle", "12-month plan"));

        MvcResult created = mockMvc.perform(post("/api/v1/ai-career-coach/workspaces")
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Staff Path"))
                .andExpect(jsonPath("$.profileId").value(PROFILE_ID.toString()))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.goals[0].title").value("Reach staff level"))
                .andReturn();

        String id = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(get("/api/v1/ai-career-coach/workspaces").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(id));

        mockMvc.perform(get("/api/v1/ai-career-coach/workspaces/" + id).with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.horizon").value("ONE_YEAR"));

        mockMvc.perform(put("/api/v1/ai-career-coach/workspaces/" + id)
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "title", "Updated Path",
                                "roadmapTitle", "12-month plan",
                                "roadmapSummary", "Focus on design leadership"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Path"));

        mockMvc.perform(get("/api/v1/ai-career-coach/workspaces/" + id + "/progress").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.workspaceId").value(id))
                .andExpect(jsonPath("$.totalGoals").value(1));

        mockMvc.perform(get("/api/v1/ai-career-coach/dashboard").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.workspaceCount").value(1))
                .andExpect(jsonPath("$.profileDisplayName").value("Alex"))
                .andExpect(jsonPath("$.candidatePrimaryRole").value("BACKEND"))
                .andExpect(jsonPath("$.activeJobsInTenant").value(9))
                .andExpect(jsonPath("$.interviewReadinessAvg").value(66.0));

        mockMvc.perform(post("/api/v1/ai-career-coach/workspaces/" + id + "/analyze").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.workspaceId").value(id))
                .andExpect(jsonPath("$.mode").value("AI_ENRICHED"))
                .andExpect(jsonPath("$.summary").value("AI enriched coaching summary"))
                .andExpect(jsonPath("$.aiExplanation").value("AI explanation of strengths and gaps"))
                .andExpect(jsonPath("$.providerId").value("stub"))
                .andExpect(jsonPath("$.promptName").value("career.coach.analysis"))
                .andExpect(jsonPath("$.promptVersion").value("1.0.0"))
                .andExpect(jsonPath("$.requestId").value("h2-req-1"))
                .andExpect(jsonPath("$.skillGaps[0].skill").value("kubernetes"))
                .andExpect(jsonPath("$.recommendations").isArray())
                .andExpect(jsonPath("$.nextActions").isArray());

        mockMvc.perform(get("/api/v1/ai-career-coach/workspaces/" + id + "/analysis").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mode").value("AI_ENRICHED"))
                .andExpect(jsonPath("$.summary").value("AI enriched coaching summary"));

        mockMvc.perform(get("/api/v1/ai-career-coach/workspaces/" + id + "/recommendations").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].source").value("career.coaching.engine"));

        MvcResult roadmapResult = mockMvc.perform(
                        post("/api/v1/ai-career-coach/workspaces/" + id + "/roadmap/generate").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.workspaceId").value(id))
                .andExpect(jsonPath("$.mode").value("AI_ENRICHED"))
                .andExpect(jsonPath("$.motivation").value("AI roadmap motivation"))
                .andExpect(jsonPath("$.sequencingExplanation").value("AI sequencing explanation"))
                .andExpect(jsonPath("$.promptName").value("career.coach.roadmap"))
                .andExpect(jsonPath("$.promptVersion").value("1.0.0"))
                .andExpect(jsonPath("$.roadmaps").isArray())
                .andExpect(jsonPath("$.roadmaps.length()").value(4))
                .andExpect(jsonPath("$.roadmaps[0].milestones").isArray())
                .andExpect(jsonPath("$.roadmaps[0].learningObjectives").isArray())
                .andExpect(jsonPath("$.goals").isArray())
                .andReturn();

        String milestoneId = objectMapper
                .readTree(roadmapResult.getResponse().getContentAsString())
                .get("roadmaps")
                .get(0)
                .get("milestones")
                .get(0)
                .get("id")
                .asText();

        mockMvc.perform(get("/api/v1/ai-career-coach/workspaces/" + id + "/roadmap").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roadmaps.length()").value(4));

        mockMvc.perform(get("/api/v1/ai-career-coach/workspaces/" + id + "/goals").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].title").isNotEmpty());

        String goalId = objectMapper
                .readTree(mockMvc.perform(get("/api/v1/ai-career-coach/workspaces/" + id + "/goals").with(auth))
                        .andReturn()
                        .getResponse()
                        .getContentAsString())
                .get(0)
                .get("id")
                .asText();

        mockMvc.perform(put("/api/v1/ai-career-coach/workspaces/" + id + "/goals/" + goalId)
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "title", "Updated generated goal",
                                "status", "IN_PROGRESS"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated generated goal"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));

        mockMvc.perform(post("/api/v1/ai-career-coach/workspaces/" + id + "/milestones/" + milestoneId + "/complete")
                        .with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.completedAt").isNotEmpty());

        mockMvc.perform(post("/api/v1/ai-career-coach/workspaces/" + id + "/progress/refresh").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.workspaceId").value(id))
                .andExpect(jsonPath("$.mode").value("AI_ENRICHED"))
                .andExpect(jsonPath("$.narrative").value("AI progress narrative"))
                .andExpect(jsonPath("$.motivation").value("AI progress motivation"))
                .andExpect(jsonPath("$.promptName").value("career.coach.progress"))
                .andExpect(jsonPath("$.promptVersion").value("1.0.0"))
                .andExpect(jsonPath("$.tips").isArray())
                .andExpect(jsonPath("$.recommendations").isArray());

        mockMvc.perform(get("/api/v1/ai-career-coach/workspaces/" + id + "/progress/history").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.workspaceId").value(id))
                .andExpect(jsonPath("$.snapshots").isArray())
                .andExpect(jsonPath("$.metrics").isArray())
                .andExpect(jsonPath("$.snapshots[0].overallProgress").isNumber());

        mockMvc.perform(get("/api/v1/ai-career-coach/workspaces/" + id + "/coach").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.narrative").value("AI progress narrative"));

        mockMvc.perform(get("/api/v1/ai-career-coach/workspaces/" + id + "/health").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.careerHealth").isNumber())
                .andExpect(jsonPath("$.healthBand").isNotEmpty());

        mockMvc.perform(get("/api/v1/ai-career-coach/workspaces/" + id + "/momentum").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.momentumScore").isNumber())
                .andExpect(jsonPath("$.consistencyScore").isNumber())
                .andExpect(jsonPath("$.momentumBand").isNotEmpty());

        mockMvc.perform(delete("/api/v1/ai-career-coach/workspaces/" + id).with(auth))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/ai-career-coach/workspaces/" + id).with(auth))
                .andExpect(status().isNotFound());
    }
}
