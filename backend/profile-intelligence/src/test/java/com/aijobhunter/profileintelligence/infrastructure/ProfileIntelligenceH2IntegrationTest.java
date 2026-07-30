package com.aijobhunter.profileintelligence.infrastructure;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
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

/**
 * Always-on integration test (H2 in PostgreSQL mode). Complements Testcontainers suite.
 */
@SpringBootTest(classes = ProfileIntelligenceH2IntegrationTest.TestApp.class)
@AutoConfigureMockMvc
class ProfileIntelligenceH2IntegrationTest {

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry registry) {
        registry.add(
                "spring.datasource.url",
                () -> "jdbc:h2:mem:pi;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH");
        registry.add("spring.datasource.username", () -> "sa");
        registry.add("spring.datasource.password", () -> "");
        registry.add("spring.datasource.driver-class-name", () -> "org.h2.Driver");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        registry.add("spring.flyway.enabled", () -> "false");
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

    RequestPostProcessor auth;

    @BeforeEach
    void setUp() {
        UserPrincipal principal = new UserPrincipal(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "h2@example.com",
                "n/a",
                true,
                Set.of("CANDIDATE", "MEMBER"));
        auth = authentication(new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
    }

    @Test
    void createGetUpdateSummary() throws Exception {
        MvcResult created = mockMvc.perform(post("/api/v1/profile")
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {
                                  "displayName": "Test User",
                                  "headline": "Engineer",
                                  "skills": [{"name": "Java", "proficiency": "ADVANCED"}],
                                  "experiences": [{"title": "Dev", "company": "Acme", "current": true}]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.displayName").value("Test User"))
                .andReturn();

        JsonNode node = objectMapper.readTree(created.getResponse().getContentAsString());
        String id = node.get("id").asText();
        long rowVersion = node.get("rowVersion").asLong();

        mockMvc.perform(get("/api/v1/profile/" + id).with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.skills[0].name").value("Java"));

        mockMvc.perform(get("/api/v1/profile/" + id + "/summary").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.skillCount").value(1));

        mockMvc.perform(put("/api/v1/profile/" + id)
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {
                                  "displayName": "Test User Updated",
                                  "expectedRowVersion": %d,
                                  "skills": [
                                    {"name": "Java", "proficiency": "EXPERT"},
                                    {"name": "Spring", "proficiency": "ADVANCED"}
                                  ]
                                }
                                """
                                        .formatted(rowVersion)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.profileVersion").value(2))
                .andExpect(jsonPath("$.skills.length()").value(2));
    }
}
