package com.aijobhunter.resumeoptimizer.infrastructure;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.aijobhunter.aiplatform.config.AIPlatformConfiguration;
import com.aijobhunter.common.error.GlobalExceptionHandler;
import com.aijobhunter.common.error.ProblemDetailWriter;
import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.jobintelligence.application.dto.JobIntelligenceDtos.CreateJobRequest;
import com.aijobhunter.jobintelligence.config.JobIntelligenceConfiguration;
import com.aijobhunter.profileintelligence.application.dto.ProfileDtos.CreateProfileRequest;
import com.aijobhunter.profileintelligence.application.dto.ProfileDtos.SkillRequest;
import com.aijobhunter.profileintelligence.config.ProfileIntelligenceConfiguration;
import com.aijobhunter.profileintelligence.domain.model.SeniorityLevel;
import com.aijobhunter.profileintelligence.domain.model.SkillProficiency;
import com.aijobhunter.resumeoptimizer.config.ResumeOptimizerConfiguration;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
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

@SpringBootTest(classes = ResumeOptimizerH2IntegrationTest.TestApp.class)
@AutoConfigureMockMvc
@TestPropertySource(
        properties = {
            "app.ai-platform.providers=stub",
            "app.job-intelligence.ai.provider=stub",
            "app.job-intelligence.ai.failover=stub",
            "app.resume-optimizer.ai.provider=stub",
            "app.resume-optimizer.ai.failover=stub"
        })
class ResumeOptimizerH2IntegrationTest {

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry registry) {
        registry.add(
                "spring.datasource.url",
                () -> "jdbc:h2:mem:ro;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH");
        registry.add("spring.datasource.username", () -> "sa");
        registry.add("spring.datasource.password", () -> "");
        registry.add("spring.datasource.driver-class-name", () -> "org.h2.Driver");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        registry.add("spring.flyway.enabled", () -> "false");
    }

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @EntityScan(basePackages = {"com.aijobhunter.resumeoptimizer.domain.model", "com.aijobhunter.profileintelligence.domain.model", "com.aijobhunter.jobintelligence.domain.model"})
    @EnableJpaRepositories(basePackages = {"com.aijobhunter.resumeoptimizer.infrastructure.persistence", "com.aijobhunter.profileintelligence.infrastructure.persistence", "com.aijobhunter.jobintelligence.infrastructure.persistence"})
    @EnableMethodSecurity
    @Import({
        ProfileIntelligenceConfiguration.class,
        AIPlatformConfiguration.class,
        JobIntelligenceConfiguration.class,
        ResumeOptimizerConfiguration.class,
        GlobalExceptionHandler.class,
        ProblemDetailWriter.class
    })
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
                "ro@example.com",
                "n/a",
                true,
                Set.of("CANDIDATE", "MEMBER"));
        auth = authentication(new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
    }

    @Test
    void optimizeGetHistoryAndRollback() throws Exception {
        CreateProfileRequest create = new CreateProfileRequest(
                "Morgan Engineer",
                "Software Engineer",
                "Builds services.",
                "morgan@example.com",
                null,
                "Austin",
                "US",
                SeniorityLevel.MID,
                5,
                true,
                List.of(
                        new SkillRequest(null, "Java", "lang", SkillProficiency.ADVANCED, 5),
                        new SkillRequest(null, "SQL", "db", SkillProficiency.INTERMEDIATE, 3)),
                null,
                null,
                null,
                null,
                null,
                null,
                null);

        MvcResult profileResult = mockMvc.perform(post("/api/v1/profile")
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(create)))
                .andExpect(status().isCreated())
                .andReturn();
        String profileId =
                objectMapper.readTree(profileResult.getResponse().getContentAsString()).get("id").asText();

        CreateJobRequest jobReq = new CreateJobRequest(
                "Backend Engineer",
                "Acme Corp",
                "Remote",
                """
                Backend Engineer role. Required: Java, Spring Boot, PostgreSQL, Docker, Kubernetes.
                Experience with REST microservices preferred.
                """,
                "https://jobs.acme/backend",
                "acme-be-1");

        MvcResult jobResult = mockMvc.perform(post("/api/v1/job-intelligence/jobs")
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(jobReq)))
                .andExpect(status().isCreated())
                .andReturn();
        String jobId = objectMapper.readTree(jobResult.getResponse().getContentAsString()).get("id").asText();

        MvcResult optResult = mockMvc.perform(post("/api/v1/resume-optimizer/optimize/" + profileId + "/" + jobId)
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"exportFormat\":\"MARKDOWN\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.profileId").value(profileId))
                .andExpect(jsonPath("$.jobId").value(jobId))
                .andExpect(jsonPath("$.scores.scoreBefore").isNumber())
                .andExpect(jsonPath("$.scores.scoreAfter").isNumber())
                .andExpect(jsonPath("$.optimizedResume").exists())
                .andExpect(jsonPath("$.originalSnapshot").exists())
                .andExpect(jsonPath("$.changeReport.changes").isArray())
                .andExpect(jsonPath("$.exportPayload").isNotEmpty())
                .andExpect(jsonPath("$.recommendations").isArray())
                .andExpect(jsonPath("$.versionNumber").value(1))
                .andReturn();

        JsonNode opt = objectMapper.readTree(optResult.getResponse().getContentAsString());
        String optimizationId = opt.get("optimizationId").asText();

        // original profile unchanged
        mockMvc.perform(get("/api/v1/profile/" + profileId).with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary").value("Builds services."));

        mockMvc.perform(get("/api/v1/resume-optimizer/" + optimizationId).with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.optimizationId").value(optimizationId));

        mockMvc.perform(get("/api/v1/resume-optimizer/history/" + profileId).with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(1))
                .andExpect(jsonPath("$.items[0].optimizationId").value(optimizationId));

        mockMvc.perform(post("/api/v1/resume-optimizer/" + optimizationId + "/rollback").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ROLLED_BACK"))
                .andExpect(jsonPath("$.rolledBack").value(true));
    }
}
