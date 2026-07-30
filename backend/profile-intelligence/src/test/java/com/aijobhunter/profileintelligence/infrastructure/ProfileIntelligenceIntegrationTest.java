package com.aijobhunter.profileintelligence.infrastructure;

import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.aijobhunter.common.error.GlobalExceptionHandler;
import com.aijobhunter.common.error.ProblemDetailWriter;
import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.profileintelligence.config.ProfileIntelligenceConfiguration;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.testcontainers.DockerClientFactory;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest(classes = ProfileIntelligenceIntegrationTest.TestApp.class)
@AutoConfigureMockMvc
@Testcontainers(disabledWithoutDocker = true)
class ProfileIntelligenceIntegrationTest {

    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("pi")
            .withUsername("pi")
            .withPassword("pi-test");

    @DynamicPropertySource
    static void datasource(DynamicPropertyRegistry registry) {
        assumeTrue(DockerClientFactory.instance().isDockerAvailable(), "Docker not available");
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "validate");
        registry.add("spring.flyway.enabled", () -> "true");
        registry.add("spring.flyway.locations", () -> "classpath:db/migration");
    }

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @EntityScan(basePackages = "com.aijobhunter.profileintelligence.domain.model")
    @EnableJpaRepositories(basePackages = "com.aijobhunter.profileintelligence.infrastructure.persistence")
    @EnableMethodSecurity
    @Import({ProfileIntelligenceConfiguration.class, GlobalExceptionHandler.class, ProblemDetailWriter.class})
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

    UUID tenantId;
    UUID userId;
    RequestPostProcessor auth;

    @BeforeEach
    void auth() {
        assumeTrue(DockerClientFactory.instance().isDockerAvailable(), "Docker not available");
        tenantId = UUID.randomUUID();
        userId = UUID.randomUUID();
        UserPrincipal principal =
                new UserPrincipal(userId, tenantId, "user@example.com", "n/a", true, Set.of("CANDIDATE", "MEMBER"));
        var token = new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
        auth = authentication(token);
    }

    @Test
    void fullCrudLifecycle() throws Exception {
        String createBody =
                """
                {
                  "displayName": "Ada Lovelace",
                  "headline": "Mathematician",
                  "summary": "Analytical engine",
                  "email": "ada@example.com",
                  "location": "London",
                  "countryCode": "GB",
                  "seniority": "SENIOR",
                  "yearsExperience": 12,
                  "openToWork": true,
                  "skills": [
                    {"name": "Mathematics", "category": "core", "proficiency": "EXPERT", "yearsUsed": 10}
                  ],
                  "experiences": [
                    {
                      "title": "Analyst",
                      "company": "Babbage Lab",
                      "location": "London",
                      "current": true,
                      "description": "Programs"
                    }
                  ],
                  "educations": [
                    {"institution": "Cambridge", "degree": "Mathematics", "fieldOfStudy": "Math"}
                  ],
                  "certifications": [
                    {"name": "Fellow", "authority": "Royal Society"}
                  ],
                  "projects": [
                    {"name": "Analytical Engine Notes", "technologies": "math,logic"}
                  ],
                  "languages": [
                    {"name": "English", "proficiency": "NATIVE"}
                  ],
                  "socialLinks": [
                    {"platform": "PORTFOLIO", "url": "https://example.com/ada", "label": "Site"}
                  ],
                  "resumeMetadata": {
                    "originalFileName": "ada.pdf",
                    "contentType": "application/pdf",
                    "storageKey": "resumes/ada.pdf",
                    "fileSizeBytes": 1024
                  }
                }
                """;

        MvcResult created = mockMvc.perform(post("/api/v1/profile")
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.displayName").value("Ada Lovelace"))
                .andExpect(jsonPath("$.skills[0].name").value("Mathematics"))
                .andExpect(jsonPath("$.profileVersion").value(1))
                .andReturn();

        JsonNode node = objectMapper.readTree(created.getResponse().getContentAsString());
        String id = node.get("id").asText();
        long rowVersion = node.get("rowVersion").asLong();

        mockMvc.perform(get("/api/v1/profile/" + id).with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resumeMetadata.originalFileName").value("ada.pdf"));

        mockMvc.perform(get("/api/v1/profile/" + id + "/summary").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.skillCount").value(1))
                .andExpect(jsonPath("$.experienceCount").value(1));

        String updateBody =
                """
                {
                  "displayName": "Augusta Ada King",
                  "headline": "Countess of Lovelace",
                  "seniority": "PRINCIPAL",
                  "yearsExperience": 15,
                  "openToWork": false,
                  "expectedRowVersion": %d,
                  "skills": [
                    {"name": "Mathematics", "proficiency": "EXPERT"},
                    {"name": "Writing", "proficiency": "ADVANCED"}
                  ]
                }
                """
                        .formatted(rowVersion);

        mockMvc.perform(put("/api/v1/profile/" + id)
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.displayName").value("Augusta Ada King"))
                .andExpect(jsonPath("$.profileVersion").value(2))
                .andExpect(jsonPath("$.skills.length()").value(2));

        mockMvc.perform(put("/api/v1/profile/" + id)
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isConflict());

        mockMvc.perform(delete("/api/v1/profile/" + id).with(auth)).andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/profile/" + id).with(auth)).andExpect(status().isNotFound());
    }

    @Test
    void validationRejectsBlankDisplayName() throws Exception {
        mockMvc.perform(post("/api/v1/profile")
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"displayName\":\"\"}"))
                .andExpect(status().isBadRequest());
    }
}
