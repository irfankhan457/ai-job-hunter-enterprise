package com.aijobhunter.companyintelligence.infrastructure;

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
import com.aijobhunter.companyintelligence.application.mapper.CompanyIntelligenceMapper;
import com.aijobhunter.companyintelligence.application.port.ApplicationQueryPort;
import com.aijobhunter.companyintelligence.application.port.ApplicationSnapshot;
import com.aijobhunter.companyintelligence.application.port.JobQueryPort;
import com.aijobhunter.companyintelligence.application.port.JobSnapshot;
import com.aijobhunter.companyintelligence.application.port.ProfileQueryPort;
import com.aijobhunter.companyintelligence.application.port.ProfileSnapshot;
import com.aijobhunter.companyintelligence.application.service.CompanyIntelligenceApplicationService;
import com.aijobhunter.companyintelligence.infrastructure.ai.AiPlatformCompanyIntelligenceAdapter;
import com.aijobhunter.companyintelligence.infrastructure.persistence.CompanyRepositoryAdapter;
import com.aijobhunter.companyintelligence.infrastructure.web.CompanyIntelligenceController;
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

@SpringBootTest(classes = CompanyIntelligenceH2IntegrationTest.TestApp.class)
@AutoConfigureMockMvc
@TestPropertySource(
        properties = {
            "app.ai-platform.providers=stub",
            "app.company-intelligence.ai.provider=stub",
            "app.company-intelligence.ai.failover=stub"
        })
class CompanyIntelligenceH2IntegrationTest {

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry registry) {
        registry.add(
                "spring.datasource.url",
                () -> "jdbc:h2:mem:co;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH");
        registry.add("spring.datasource.username", () -> "sa");
        registry.add("spring.datasource.password", () -> "");
        registry.add("spring.datasource.driver-class-name", () -> "org.h2.Driver");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        registry.add("spring.flyway.enabled", () -> "false");
    }

    static final UUID JOB_ID = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
    static final UUID APP_ID = UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb");
    static final UUID PROFILE_ID = UUID.fromString("cccccccc-cccc-cccc-cccc-cccccccccccc");

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @EntityScan(basePackages = "com.aijobhunter.companyintelligence.domain.model")
    @EnableJpaRepositories(basePackages = "com.aijobhunter.companyintelligence.infrastructure.persistence")
    @EnableMethodSecurity
    @ComponentScan(
            basePackageClasses = {
                CompanyIntelligenceApplicationService.class,
                CompanyIntelligenceMapper.class,
                AiPlatformCompanyIntelligenceAdapter.class,
                CompanyRepositoryAdapter.class,
                CompanyIntelligenceController.class
            },
            excludeFilters =
                    @ComponentScan.Filter(
                            type = FilterType.REGEX,
                            pattern =
                                    "com\\.aijobhunter\\.companyintelligence\\.infrastructure\\.(profile|job|application)\\..*"))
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
        JobQueryPort jobQueryPort() {
            return (tenantId, jobId) -> jobId.equals(JOB_ID)
                    ? Optional.of(new JobSnapshot(JOB_ID, "Senior Java Engineer", "Val Systems"))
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
                "co@example.com",
                "n/a",
                true,
                Set.of("CANDIDATE", "MEMBER"));
        auth = authentication(new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
    }

    @Test
    void companyLifecycleInsightsWatchlistNotesAndLinks() throws Exception {
        String createBody = objectMapper.writeValueAsString(Map.ofEntries(
                Map.entry("name", "Val Systems"),
                Map.entry("domain", "val.example"),
                Map.entry("industry", "Software"),
                Map.entry("companySize", "MID"),
                Map.entry("headquarters", "Remote"),
                Map.entry("officeLocations", java.util.List.of("SF", "NYC")),
                Map.entry("technologyStack", java.util.List.of("Java", "Kubernetes")),
                Map.entry("hiringTrends", java.util.List.of("Platform hiring")),
                Map.entry("hiringStatus", "ACTIVE"),
                Map.entry("salaryMin", 150000),
                Map.entry("salaryMax", 200000),
                Map.entry("salaryCurrency", "USD"),
                Map.entry("benefits", java.util.List.of("Equity")),
                Map.entry("workModel", "HYBRID"),
                Map.entry("visaSponsorship", true),
                Map.entry("interviewDifficulty", "HARD"),
                Map.entry("interviewProcess", java.util.List.of("Phone", "Onsite")),
                Map.entry("cultureNotes", "Collaborative engineering culture"),
                Map.entry("description", "Builds cloud platforms")));

        MvcResult created = mockMvc.perform(post("/api/v1/company-intelligence/companies")
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Val Systems"))
                .andExpect(jsonPath("$.technologyStack[0]").value("Java"))
                .andExpect(jsonPath("$.visaSponsorship").value(true))
                .andReturn();

        String companyId = objectMapper
                .readTree(created.getResponse().getContentAsString())
                .get("id")
                .asText();

        mockMvc.perform(get("/api/v1/company-intelligence/companies/" + companyId).with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.industry").value("Software"));

        mockMvc.perform(put("/api/v1/company-intelligence/companies/" + companyId)
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("cultureNotes", "Updated culture"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cultureNotes").value("Updated culture"));

        mockMvc.perform(post("/api/v1/company-intelligence/companies/" + companyId + "/insights").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.companyId").value(companyId));

        mockMvc.perform(get("/api/v1/company-intelligence/companies/" + companyId + "/insights").with(auth))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/company-intelligence/companies/" + companyId + "/notes")
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("body", "Spoke with hiring manager"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.body").value("Spoke with hiring manager"));

        mockMvc.perform(get("/api/v1/company-intelligence/companies/" + companyId + "/notes").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].body").value("Spoke with hiring manager"));

        mockMvc.perform(post("/api/v1/company-intelligence/watchlist/" + companyId).with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.onWatchlist").value(true));

        mockMvc.perform(get("/api/v1/company-intelligence/watchlist").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(companyId));

        mockMvc.perform(post("/api/v1/company-intelligence/companies/" + companyId + "/jobs/" + JOB_ID).with(auth))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.jobId").value(JOB_ID.toString()))
                .andExpect(jsonPath("$.jobTitle").value("Senior Java Engineer"));

        mockMvc.perform(get("/api/v1/company-intelligence/companies/" + companyId + "/jobs").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].jobId").value(JOB_ID.toString()));

        mockMvc.perform(post("/api/v1/company-intelligence/companies/" + companyId + "/applications/" + APP_ID)
                        .with(auth))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.applicationId").value(APP_ID.toString()))
                .andExpect(jsonPath("$.status").value("APPLIED"));

        mockMvc.perform(get("/api/v1/company-intelligence/companies?q=Val").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Val Systems"));

        mockMvc.perform(delete("/api/v1/company-intelligence/watchlist/" + companyId).with(auth))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete("/api/v1/company-intelligence/companies/" + companyId).with(auth))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/company-intelligence/companies/" + companyId).with(auth))
                .andExpect(status().isNotFound());
    }
}
