package com.aijobhunter.recruiterintelligence.infrastructure;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.aijobhunter.aiplatform.config.AIPlatformConfiguration;
import com.aijobhunter.common.error.GlobalExceptionHandler;
import com.aijobhunter.common.error.ProblemDetailWriter;
import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.recruiterintelligence.application.mapper.RecruiterIntelligenceMapper;
import com.aijobhunter.recruiterintelligence.application.port.ApplicationQueryPort;
import com.aijobhunter.recruiterintelligence.application.port.ApplicationSnapshot;
import com.aijobhunter.recruiterintelligence.application.port.CompanyQueryPort;
import com.aijobhunter.recruiterintelligence.application.port.CompanySnapshot;
import com.aijobhunter.recruiterintelligence.application.port.ProfileQueryPort;
import com.aijobhunter.recruiterintelligence.application.port.ProfileSnapshot;
import com.aijobhunter.recruiterintelligence.application.service.RecruiterIntelligenceApplicationService;
import com.aijobhunter.recruiterintelligence.infrastructure.ai.AiPlatformRecruiterIntelligenceAdapter;
import com.aijobhunter.recruiterintelligence.infrastructure.persistence.RecruiterRepositoryAdapter;
import com.aijobhunter.recruiterintelligence.infrastructure.web.RecruiterIntelligenceController;
import com.fasterxml.jackson.databind.ObjectMapper;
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

@SpringBootTest(classes = RecruiterIntelligenceH2IntegrationTest.TestApp.class)
@AutoConfigureMockMvc
@TestPropertySource(
        properties = {
            "app.ai-platform.providers=stub",
            "app.recruiter-intelligence.ai.provider=stub",
            "app.recruiter-intelligence.ai.failover=stub"
        })
class RecruiterIntelligenceH2IntegrationTest {

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry registry) {
        registry.add(
                "spring.datasource.url",
                () -> "jdbc:h2:mem:ri;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH");
        registry.add("spring.datasource.username", () -> "sa");
        registry.add("spring.datasource.password", () -> "");
        registry.add("spring.datasource.driver-class-name", () -> "org.h2.Driver");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        registry.add("spring.flyway.enabled", () -> "false");
    }

    static final UUID COMPANY_ID = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
    static final UUID APP_ID = UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb");
    static final UUID PROFILE_ID = UUID.fromString("cccccccc-cccc-cccc-cccc-cccccccccccc");
    static final UUID JOB_ID = UUID.fromString("dddddddd-dddd-dddd-dddd-dddddddddddd");

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @EntityScan(basePackages = "com.aijobhunter.recruiterintelligence.domain.model")
    @EnableJpaRepositories(basePackages = "com.aijobhunter.recruiterintelligence.infrastructure.persistence")
    @EnableMethodSecurity
    @ComponentScan(
            basePackageClasses = {
                RecruiterIntelligenceApplicationService.class,
                RecruiterIntelligenceMapper.class,
                AiPlatformRecruiterIntelligenceAdapter.class,
                RecruiterRepositoryAdapter.class,
                RecruiterIntelligenceController.class
            },
            excludeFilters =
                    @ComponentScan.Filter(
                            type = FilterType.REGEX,
                            pattern =
                                    "com\\.aijobhunter\\.recruiterintelligence\\.infrastructure\\.(profile|company|application)\\..*"))
    @Import({AIPlatformConfiguration.class, GlobalExceptionHandler.class, ProblemDetailWriter.class})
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
        CompanyQueryPort companyQueryPort() {
            return (principal, companyId) -> companyId.equals(COMPANY_ID)
                    ? Optional.of(new CompanySnapshot(COMPANY_ID, "Val Systems", "val.example"))
                    : Optional.empty();
        }

        @Bean
        ApplicationQueryPort applicationQueryPort() {
            return (principal, applicationId) -> applicationId.equals(APP_ID)
                    ? Optional.of(new ApplicationSnapshot(APP_ID, PROFILE_ID, JOB_ID, "APPLIED"))
                    : Optional.empty();
        }

        @Bean
        ProfileQueryPort profileQueryPort() {
            return (principal, profileId) -> profileId.equals(PROFILE_ID)
                    ? Optional.of(new ProfileSnapshot(PROFILE_ID, "Tester", "Engineer"))
                    : Optional.empty();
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
                "ri@example.com",
                "n/a",
                true,
                Set.of("CANDIDATE", "MEMBER"));
        auth = authentication(new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
    }

    @Test
    void recruiterLifecycle() throws Exception {
        String createBody = objectMapper.writeValueAsString(Map.ofEntries(
                Map.entry("fullName", "Jane Recruiter"),
                Map.entry("email", "jane@val.example"),
                Map.entry("phone", "+15551212"),
                Map.entry("linkedinUrl", "https://linkedin.com/in/jane"),
                Map.entry("title", "Technical Recruiter"),
                Map.entry("companyId", COMPANY_ID.toString()),
                Map.entry("status", "ACTIVE"),
                Map.entry("priority", "HIGH"),
                Map.entry("tags", java.util.List.of("java", "platform")),
                Map.entry("relationshipScore", 30),
                Map.entry("rating", 4),
                Map.entry("notesSummary", "Met at meetup")));

        MvcResult created = mockMvc.perform(post("/api/v1/recruiter-intelligence/recruiters")
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fullName").value("Jane Recruiter"))
                .andExpect(jsonPath("$.companyName").value("Val Systems"))
                .andExpect(jsonPath("$.priority").value("HIGH"))
                .andReturn();

        String recruiterId = objectMapper
                .readTree(created.getResponse().getContentAsString())
                .get("id")
                .asText();

        mockMvc.perform(get("/api/v1/recruiter-intelligence/recruiters/" + recruiterId).with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("jane@val.example"));

        mockMvc.perform(put("/api/v1/recruiter-intelligence/recruiters/" + recruiterId)
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("rating", 5))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rating").value(5));

        mockMvc.perform(post("/api/v1/recruiter-intelligence/recruiters/" + recruiterId + "/insights").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.recruiterId").value(recruiterId));

        mockMvc.perform(post("/api/v1/recruiter-intelligence/recruiters/" + recruiterId + "/notes")
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("body", "Sent thank-you email"))))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/recruiter-intelligence/recruiters/" + recruiterId + "/communications")
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "channel", "EMAIL",
                                "direction", "OUTBOUND",
                                "subject", "Hello",
                                "body", "Nice meeting you"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.channel").value("EMAIL"));

        mockMvc.perform(get("/api/v1/recruiter-intelligence/recruiters/" + recruiterId + "/communications")
                        .with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].subject").value("Hello"));

        mockMvc.perform(post("/api/v1/recruiter-intelligence/recruiters/" + recruiterId + "/follow-ups")
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("dueAt", "2026-08-15T12:00:00Z", "message", "Follow up"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("OPEN"));

        mockMvc.perform(get("/api/v1/recruiter-intelligence/follow-ups").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].message").value("Follow up"));

        mockMvc.perform(post("/api/v1/recruiter-intelligence/favorites/" + recruiterId).with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.favorite").value(true));

        mockMvc.perform(get("/api/v1/recruiter-intelligence/favorites").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(recruiterId));

        mockMvc.perform(post("/api/v1/recruiter-intelligence/recruiters/" + recruiterId + "/applications/" + APP_ID)
                        .with(auth))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("APPLIED"));

        mockMvc.perform(get("/api/v1/recruiter-intelligence/analytics").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalRecruiters").value(1))
                .andExpect(jsonPath("$.favorites").value(1));

        mockMvc.perform(delete("/api/v1/recruiter-intelligence/recruiters/" + recruiterId).with(auth))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/recruiter-intelligence/recruiters/" + recruiterId).with(auth))
                .andExpect(status().isNotFound());
    }
}
