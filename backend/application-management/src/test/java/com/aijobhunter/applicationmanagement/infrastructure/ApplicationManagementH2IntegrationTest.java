package com.aijobhunter.applicationmanagement.infrastructure;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.aijobhunter.aiplatform.config.AIPlatformConfiguration;
import com.aijobhunter.applicationmanagement.config.ApplicationManagementConfiguration;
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

@SpringBootTest(classes = ApplicationManagementH2IntegrationTest.TestApp.class)
@AutoConfigureMockMvc
@TestPropertySource(
        properties = {
            "app.ai-platform.providers=stub",
            "app.job-intelligence.ai.provider=stub",
            "app.job-intelligence.ai.failover=stub",
            "app.resume-optimizer.ai.provider=stub",
            "app.resume-optimizer.ai.failover=stub"
        })
class ApplicationManagementH2IntegrationTest {

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry registry) {
        registry.add(
                "spring.datasource.url",
                () -> "jdbc:h2:mem:am;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH");
        registry.add("spring.datasource.username", () -> "sa");
        registry.add("spring.datasource.password", () -> "");
        registry.add("spring.datasource.driver-class-name", () -> "org.h2.Driver");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        registry.add("spring.flyway.enabled", () -> "false");
    }

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @EntityScan(basePackages = {"com.aijobhunter.applicationmanagement.domain.model", "com.aijobhunter.profileintelligence.domain.model", "com.aijobhunter.jobintelligence.domain.model", "com.aijobhunter.resumeoptimizer.domain.model"})
    @EnableJpaRepositories(basePackages = {"com.aijobhunter.applicationmanagement.infrastructure.persistence", "com.aijobhunter.profileintelligence.infrastructure.persistence", "com.aijobhunter.jobintelligence.infrastructure.persistence", "com.aijobhunter.resumeoptimizer.infrastructure.persistence"})
    @EnableMethodSecurity
    @Import({
        ProfileIntelligenceConfiguration.class,
        AIPlatformConfiguration.class,
        JobIntelligenceConfiguration.class,
        ResumeOptimizerConfiguration.class,
        ApplicationManagementConfiguration.class,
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
                "am@example.com",
                "n/a",
                true,
                Set.of("CANDIDATE", "MEMBER"));
        auth = authentication(new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
    }

    @Test
    void createGetStatusProfileDashboard() throws Exception {
        CreateProfileRequest create = new CreateProfileRequest(
                "Casey Candidate",
                "Backend Engineer",
                "Builds services.",
                "casey@example.com",
                null,
                "Remote",
                "US",
                SeniorityLevel.SENIOR,
                6,
                true,
                List.of(new SkillRequest(null, "Java", "lang", SkillProficiency.EXPERT, 6)),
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
                "Senior Backend Engineer",
                "Acme Systems",
                "Remote",
                "Java Spring Boot PostgreSQL. Remote role.",
                "https://jobs.acme/be",
                "acme-be");

        MvcResult jobResult = mockMvc.perform(post("/api/v1/job-intelligence/jobs")
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(jobReq)))
                .andExpect(status().isCreated())
                .andReturn();
        String jobId = objectMapper.readTree(jobResult.getResponse().getContentAsString()).get("id").asText();

        String createBody =
                """
                {
                  "profileId": "%s",
                  "jobId": "%s",
                  "recruiterName": "Jordan Recruiter",
                  "recruiterEmail": "jordan@acme.com",
                  "initialNote": "Prepared materials",
                  "followUpAt": "2030-01-15T10:00:00Z"
                }
                """
                        .formatted(profileId, jobId);

        MvcResult appResult = mockMvc.perform(post("/api/v1/applications")
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.profileId").value(profileId))
                .andExpect(jsonPath("$.jobId").value(jobId))
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andExpect(jsonPath("$.recruiterName").value("Jordan Recruiter"))
                .andExpect(jsonPath("$.notes").isArray())
                .andExpect(jsonPath("$.timeline").isArray())
                .andExpect(jsonPath("$.activityHistory").isArray())
                .andExpect(jsonPath("$.metrics").exists())
                .andReturn();

        JsonNode app = objectMapper.readTree(appResult.getResponse().getContentAsString());
        String appId = app.get("id").asText();

        mockMvc.perform(get("/api/v1/applications/" + appId).with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(appId))
                .andExpect(jsonPath("$.titleSnapshot").value("Senior Backend Engineer"));

        mockMvc.perform(put("/api/v1/applications/" + appId + "/status")
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {
                                  "status": "APPLIED",
                                  "reason": "Submitted online",
                                  "note": "Applied via careers page"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPLIED"))
                .andExpect(jsonPath("$.statusVersion").value(2))
                .andExpect(jsonPath("$.appliedAt").isNotEmpty());

        mockMvc.perform(get("/api/v1/applications/profile/" + profileId).with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(appId))
                .andExpect(jsonPath("$[0].status").value("APPLIED"));

        mockMvc.perform(get("/api/v1/applications/dashboard").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalApplications").value(1))
                .andExpect(jsonPath("$.countsByStatus.APPLIED").value(1))
                .andExpect(jsonPath("$.recent").isArray())
                .andExpect(jsonPath("$.metrics.activePipeline").value(1));
    }
}
