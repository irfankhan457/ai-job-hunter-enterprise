package com.aijobhunter.interviewintelligence.infrastructure;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.aijobhunter.common.ddd.SpringDomainEventPublisher;
import com.aijobhunter.common.error.GlobalExceptionHandler;
import com.aijobhunter.common.error.ProblemDetailWriter;
import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.aiplatform.config.AIPlatformConfiguration;
import com.aijobhunter.interviewintelligence.application.mapper.InterviewIntelligenceMapper;
import com.aijobhunter.interviewintelligence.application.pipeline.DeterministicQuestionEngine;
import com.aijobhunter.interviewintelligence.application.pipeline.InterviewQuestionCatalog;
import com.aijobhunter.interviewintelligence.application.port.JobQueryPort;
import com.aijobhunter.interviewintelligence.application.port.JobSnapshot;
import com.aijobhunter.interviewintelligence.application.port.ProfileQueryPort;
import com.aijobhunter.interviewintelligence.application.port.ProfileSnapshot;
import com.aijobhunter.interviewintelligence.application.service.InterviewIntelligenceApplicationService;
import com.aijobhunter.interviewintelligence.application.service.InterviewIntelligenceMaintenanceService;
import com.aijobhunter.interviewintelligence.application.service.LearningIntelligenceApplicationService;
import com.aijobhunter.interviewintelligence.application.service.MockInterviewApplicationService;
import com.aijobhunter.interviewintelligence.infrastructure.ai.AiPlatformInterviewAdapter;
import com.aijobhunter.interviewintelligence.infrastructure.metrics.InMemoryInterviewIntelligenceMetrics;
import com.aijobhunter.interviewintelligence.config.InterviewIntelligenceProperties;
import com.aijobhunter.interviewintelligence.infrastructure.persistence.InterviewAiAuditRepositoryAdapter;
import com.aijobhunter.interviewintelligence.infrastructure.persistence.InterviewPrepRepositoryAdapter;
import com.aijobhunter.interviewintelligence.infrastructure.persistence.MockInterviewRepositoryAdapter;
import com.aijobhunter.interviewintelligence.infrastructure.web.InterviewIntelligenceController;
import com.aijobhunter.interviewintelligence.infrastructure.web.LearningIntelligenceController;
import com.aijobhunter.interviewintelligence.infrastructure.web.MockInterviewController;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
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

@SpringBootTest(classes = InterviewIntelligenceApiH2IntegrationTest.TestApp.class)
@AutoConfigureMockMvc
class InterviewIntelligenceApiH2IntegrationTest {

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry registry) {
        registry.add(
                "spring.datasource.url",
                () -> "jdbc:h2:mem:ii-api;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH");
        registry.add("spring.datasource.username", () -> "sa");
        registry.add("spring.datasource.password", () -> "");
        registry.add("spring.datasource.driver-class-name", () -> "org.h2.Driver");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        registry.add("spring.flyway.enabled", () -> "false");
        registry.add("app.ai-platform.providers", () -> "stub");
        registry.add("app.interview-intelligence.ai.provider", () -> "stub");
        registry.add("app.interview-intelligence.ai.failover", () -> "stub");
        registry.add("app.interview-intelligence.ai.enrich-top-k", () -> "3");
        registry.add("app.interview-intelligence.ai.model-answer-top-k", () -> "2");
        registry.add("app.interview-intelligence.jobs.enabled", () -> "false");
    }

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @EntityScan(basePackages = "com.aijobhunter.interviewintelligence.domain.model")
    @EnableJpaRepositories(basePackages = "com.aijobhunter.interviewintelligence.infrastructure.persistence")
    @EnableMethodSecurity
    @EnableConfigurationProperties(InterviewIntelligenceProperties.class)
    @Import({
        InterviewPrepRepositoryAdapter.class,
        MockInterviewRepositoryAdapter.class,
        InterviewAiAuditRepositoryAdapter.class,
        InterviewIntelligenceApplicationService.class,
        MockInterviewApplicationService.class,
        LearningIntelligenceApplicationService.class,
        InterviewIntelligenceMaintenanceService.class,
        InterviewIntelligenceMapper.class,
        InterviewQuestionCatalog.class,
        DeterministicQuestionEngine.class,
        AiPlatformInterviewAdapter.class,
        InMemoryInterviewIntelligenceMetrics.class,
        AIPlatformConfiguration.class,
        InterviewIntelligenceController.class,
        MockInterviewController.class,
        LearningIntelligenceController.class,
        GlobalExceptionHandler.class,
        ProblemDetailWriter.class,
        SpringDomainEventPublisher.class
    })
    static class TestApp {
        static final UUID PROFILE_ID = UUID.randomUUID();
        static final UUID JOB_ID = UUID.randomUUID();

        @Bean
        ProfileQueryPort profileQueryPort() {
            return (principal, profileId) -> {
                if (!PROFILE_ID.equals(profileId)) {
                    throw com.aijobhunter.common.error.ApiException.notFound("Profile not found");
                }
                return new ProfileSnapshot(
                        PROFILE_ID, "Ada Lovelace", "Engineer", "SENIOR", 8, List.of("java", "spring"));
            };
        }

        @Bean
        JobQueryPort jobQueryPort() {
            return (tenantId, jobId) -> {
                if (!JOB_ID.equals(jobId)) {
                    return Optional.empty();
                }
                return Optional.of(new JobSnapshot(
                        JOB_ID,
                        "Senior Java Engineer",
                        "Acme",
                        "Remote",
                        "Build Spring Boot services with PostgreSQL and Redis",
                        "SENIOR",
                        List.of("java", "spring", "postgresql", "redis")));
            };
        }

        @Bean
        ObjectMapper objectMapper() {
            return new ObjectMapper().findAndRegisterModules();
        }

        @Bean
        SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
            http.csrf(AbstractHttpConfigurer::disable)
                    .authorizeHttpRequests(auth -> auth.anyRequest().authenticated());
            return http.build();
        }
    }

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    RequestPostProcessor auth;
    UserPrincipal principal;

    @BeforeEach
    void setUp() {
        principal = new UserPrincipal(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "ii@example.com",
                "n/a",
                true,
                Set.of("CANDIDATE", "MEMBER"));
        auth = authentication(new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
    }

    @Test
    void createGetProgressReadinessUpdateListDelete() throws Exception {
        String createBody = """
                {
                  "profileId": "%s",
                  "jobId": "%s",
                  "companyContext": { "name": "Acme", "notes": "Product company" },
                  "interviewMeta": { "type": "VIDEO" }
                }
                """.formatted(TestApp.PROFILE_ID, TestApp.JOB_ID);

        MvcResult created = mockMvc.perform(post("/api/v1/interview-intelligence/prep")
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.profileId").value(TestApp.PROFILE_ID.toString()))
                .andExpect(jsonPath("$.jobId").value(TestApp.JOB_ID.toString()))
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andExpect(jsonPath("$.profileDisplayName").value("Ada Lovelace"))
                .andExpect(jsonPath("$.jobTitle").value("Senior Java Engineer"))
                .andExpect(jsonPath("$.companyContext.name").value("Acme"))
                .andReturn();

        JsonNode node = objectMapper.readTree(created.getResponse().getContentAsString());
        String prepId = node.get("id").asText();

        mockMvc.perform(get("/api/v1/interview-intelligence/prep/" + prepId).with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(prepId));

        mockMvc.perform(get("/api/v1/interview-intelligence/prep/" + prepId + "/progress").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.workspaceId").value(prepId))
                .andExpect(jsonPath("$.questionCount").value(0))
                .andExpect(jsonPath("$.readinessScore").value(0.0));

        mockMvc.perform(get("/api/v1/interview-intelligence/prep/" + prepId + "/readiness").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.workspaceId").value(prepId))
                .andExpect(jsonPath("$.status").value("DRAFT"));

        mockMvc.perform(put("/api/v1/interview-intelligence/prep/" + prepId + "/metadata")
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "companyContext": { "name": "Acme Corp", "notes": "Updated" } }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.companyContext.name").value("Acme Corp"));

        mockMvc.perform(get("/api/v1/interview-intelligence/prep").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(prepId));

        mockMvc.perform(post("/api/v1/interview-intelligence/prep")
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isConflict());

        mockMvc.perform(delete("/api/v1/interview-intelligence/prep/" + prepId).with(auth))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/interview-intelligence/prep/" + prepId).with(auth))
                .andExpect(status().isNotFound());
    }

    @Test
    void generateAndListQuestionsAndCatalog() throws Exception {
        String createBody = """
                { "profileId": "%s", "jobId": "%s" }
                """.formatted(TestApp.PROFILE_ID, TestApp.JOB_ID);
        MvcResult created = mockMvc.perform(post("/api/v1/interview-intelligence/prep")
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andReturn();
        String prepId = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(post("/api/v1/interview-intelligence/questions/generate/" + prepId)
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"maxQuestions\":10}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.generatedCount").value(org.hamcrest.Matchers.greaterThan(0)))
                .andExpect(jsonPath("$.questions[0].source").value("DETERMINISTIC"));

        mockMvc.perform(get("/api/v1/interview-intelligence/questions/prep/" + prepId).with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].body").isNotEmpty());

        mockMvc.perform(post("/api/v1/interview-intelligence/questions/preview")
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "profileId": "%s",
                                  "jobId": "%s",
                                  "maxQuestions": 5,
                                  "seed": 42
                                }
                                """.formatted(TestApp.PROFILE_ID, TestApp.JOB_ID)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(org.hamcrest.Matchers.greaterThan(0)));

        mockMvc.perform(get("/api/v1/interview-intelligence/questions/categories").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").isString());
        mockMvc.perform(get("/api/v1/interview-intelligence/questions/technologies").with(auth))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/interview-intelligence/questions/difficulties").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
        mockMvc.perform(get("/api/v1/interview-intelligence/questions/catalog").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.categories").isArray());

        mockMvc.perform(post("/api/v1/interview-intelligence/questions/enrich/" + prepId)
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"maxQuestions\":2}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.workspaceId").value(prepId))
                .andExpect(jsonPath("$.enrichments").isArray());

        mockMvc.perform(get("/api/v1/interview-intelligence/questions/enriched/" + prepId).with(auth))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/interview-intelligence/model-answers/generate/" + prepId)
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"maxQuestions\":2}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.workspaceId").value(prepId))
                .andExpect(jsonPath("$.answers").isArray())
                .andExpect(jsonPath("$.generated").value(org.hamcrest.Matchers.greaterThan(0)))
                .andExpect(jsonPath("$.answers[0].body").isNotEmpty())
                .andExpect(jsonPath("$.answers[0].confidence").isNotEmpty());

        mockMvc.perform(get("/api/v1/interview-intelligence/model-answers/" + prepId).with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].body").isNotEmpty())
                .andExpect(jsonPath("$[0].questionBody").isNotEmpty())
                .andExpect(jsonPath("$[0].keyDiscussionPoints").isArray())
                .andExpect(jsonPath("$[0].commonMistakes").isArray())
                .andExpect(jsonPath("$[0].followUpTopics").isArray());

        MvcResult questions = mockMvc.perform(
                        get("/api/v1/interview-intelligence/questions/prep/" + prepId).with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].source").value("DETERMINISTIC"))
                .andReturn();
        String questionId = objectMapper
                .readTree(questions.getResponse().getContentAsString())
                .get(0)
                .get("id")
                .asText();

        MvcResult practice = mockMvc.perform(
                        post("/api/v1/interview-intelligence/practice/submit/" + prepId + "/" + questionId)
                                .with(auth)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                          "answerText": "I used STAR to explain ownership of a Spring Boot feature delivery.",
                                          "evaluate": true
                                        }
                                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.answerText").isNotEmpty())
                .andExpect(jsonPath("$.overallScore").isNumber())
                .andExpect(jsonPath("$.questionBody").isNotEmpty())
                .andReturn();
        String practiceId = objectMapper
                .readTree(practice.getResponse().getContentAsString())
                .get("id")
                .asText();

        mockMvc.perform(get("/api/v1/interview-intelligence/practice/" + prepId).with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(practiceId));
        mockMvc.perform(get("/api/v1/interview-intelligence/practice/history/" + prepId + "/" + questionId)
                        .with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(practiceId));
        mockMvc.perform(get("/api/v1/interview-intelligence/practice/answer/" + prepId + "/" + practiceId)
                        .with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.confidence").isNotEmpty());

        MvcResult mockCreated = mockMvc.perform(post("/api/v1/interview-intelligence/mock/sessions")
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "prepId": "%s",
                                  "mode": "QUICK",
                                  "questionCount": 2,
                                  "timeLimitSec": 90,
                                  "enrichQuestions": false
                                }
                                """.formatted(prepId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("READY"))
                .andExpect(jsonPath("$.questionCount").value(2))
                .andReturn();
        String sessionId = objectMapper
                .readTree(mockCreated.getResponse().getContentAsString())
                .get("id")
                .asText();
        String mockItemId = objectMapper
                .readTree(mockCreated.getResponse().getContentAsString())
                .get("items")
                .get(0)
                .get("id")
                .asText();

        mockMvc.perform(post("/api/v1/interview-intelligence/mock/sessions/" + sessionId + "/start").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));

        mockMvc.perform(get("/api/v1/interview-intelligence/mock/sessions/" + sessionId + "/next").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(mockItemId));

        mockMvc.perform(post("/api/v1/interview-intelligence/mock/sessions/" + sessionId + "/answers")
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "mockItemId": "%s",
                                  "answerText": "I owned the feature end-to-end and measured success with SLOs.",
                                  "durationSec": 40
                                }
                                """.formatted(mockItemId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.answeredCount").value(1));

        mockMvc.perform(post("/api/v1/interview-intelligence/mock/sessions/" + sessionId + "/pause").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PAUSED"));
        mockMvc.perform(post("/api/v1/interview-intelligence/mock/sessions/" + sessionId + "/resume").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));

        mockMvc.perform(get("/api/v1/interview-intelligence/mock/history/prep/" + prepId).with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(sessionId));

        mockMvc.perform(post("/api/v1/interview-intelligence/learning/plan/" + prepId).with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.prepId").value(prepId))
                .andExpect(jsonPath("$.totalItems").value(org.hamcrest.Matchers.greaterThan(0)));
        mockMvc.perform(get("/api/v1/interview-intelligence/learning/gaps/" + prepId).with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.prepId").value(prepId));
        mockMvc.perform(get("/api/v1/interview-intelligence/learning/readiness/" + prepId).with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.overallScore").isNumber())
                .andExpect(jsonPath("$.breakdown.technicalKnowledge").exists());
        mockMvc.perform(get("/api/v1/interview-intelligence/learning/progress/" + prepId).with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nextRecommendation").isNotEmpty());
        mockMvc.perform(get("/api/v1/interview-intelligence/learning/recommendations/" + prepId + "/history")
                        .with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.recommendations").isArray());
    }

    @Test
    void validationRejectsMissingProfileAndJob() throws Exception {
        mockMvc.perform(post("/api/v1/interview-intelligence/prep")
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }
}
