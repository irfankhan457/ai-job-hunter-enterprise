package com.aijobhunter.jobintelligence.infrastructure;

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

@SpringBootTest(classes = JobIntelligenceH2IntegrationTest.TestApp.class)
@AutoConfigureMockMvc
@TestPropertySource(
        properties = {
            "app.ai-platform.providers=stub",
            "app.job-intelligence.ai.provider=stub",
            "app.job-intelligence.ai.failover=stub"
        })
class JobIntelligenceH2IntegrationTest {

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry registry) {
        registry.add(
                "spring.datasource.url",
                () -> "jdbc:h2:mem:ji;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH");
        registry.add("spring.datasource.username", () -> "sa");
        registry.add("spring.datasource.password", () -> "");
        registry.add("spring.datasource.driver-class-name", () -> "org.h2.Driver");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        registry.add("spring.flyway.enabled", () -> "false");
    }

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @EntityScan(basePackages = {"com.aijobhunter.jobintelligence.domain.model", "com.aijobhunter.profileintelligence.domain.model"})
    @EnableJpaRepositories(basePackages = {"com.aijobhunter.jobintelligence.infrastructure.persistence", "com.aijobhunter.profileintelligence.infrastructure.persistence"})
    @EnableMethodSecurity
    @Import({
        ProfileIntelligenceConfiguration.class,
        AIPlatformConfiguration.class,
        JobIntelligenceConfiguration.class,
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
                "ji@example.com",
                "n/a",
                true,
                Set.of("CANDIDATE", "MEMBER"));
        auth = authentication(new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
    }

    @Test
    void createJobMatchAndList() throws Exception {
        CreateProfileRequest profileReq = new CreateProfileRequest(
                "Riley Candidate",
                "Backend Engineer",
                "Java and Spring services.",
                "riley@example.com",
                null,
                "Remote",
                "US",
                SeniorityLevel.SENIOR,
                6,
                true,
                List.of(
                        new SkillRequest(null, "Java", null, SkillProficiency.EXPERT, 6),
                        new SkillRequest(null, "Spring", null, SkillProficiency.ADVANCED, 5),
                        new SkillRequest(null, "PostgreSQL", null, SkillProficiency.ADVANCED, 4),
                        new SkillRequest(null, "Docker", null, SkillProficiency.INTERMEDIATE, 3)),
                null,
                null,
                null,
                null,
                null,
                null,
                null);

        MvcResult profileRes = mockMvc.perform(post("/api/v1/profile")
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(profileReq)))
                .andExpect(status().isCreated())
                .andReturn();
        String profileId =
                objectMapper.readTree(profileRes.getResponse().getContentAsString()).get("id").asText();

        CreateJobRequest jobReq = new CreateJobRequest(
                "Senior Backend Engineer",
                "Acme Systems",
                "Remote",
                """
                Remote Senior Backend Engineer. 5+ years experience.
                Required: Java, Spring Boot, PostgreSQL, Docker, Kubernetes.
                Salary $150,000 - $180,000 USD. Visa sponsorship available.
                """,
                "https://jobs.acme/1",
                "acme-1");

        mockMvc.perform(post("/api/v1/job-intelligence/jobs")
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(jobReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.company").value("Acme Systems"))
                .andExpect(jsonPath("$.remoteAllowed").value(true))
                .andExpect(jsonPath("$.skills").isArray());

        // duplicate should return existing
        mockMvc.perform(post("/api/v1/job-intelligence/jobs")
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(jobReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.duplicate").value(true));

        MvcResult matchRes = mockMvc.perform(post("/api/v1/job-intelligence/match/" + profileId).with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.profileId").value(profileId))
                .andExpect(jsonPath("$.matches").isArray())
                .andExpect(jsonPath("$.matches[0].matchScore").isNumber())
                .andExpect(jsonPath("$.matches[0].rank").value(1))
                .andReturn();

        JsonNode matches = objectMapper.readTree(matchRes.getResponse().getContentAsString()).get("matches");
        org.junit.jupiter.api.Assertions.assertTrue(matches.size() >= 1);

        mockMvc.perform(get("/api/v1/job-intelligence/matches/" + profileId).with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].jobTitle").value("Senior Backend Engineer"));
    }
}
