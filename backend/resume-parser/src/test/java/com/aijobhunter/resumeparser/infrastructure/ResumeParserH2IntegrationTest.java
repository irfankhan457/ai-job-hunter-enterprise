package com.aijobhunter.resumeparser.infrastructure;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.aijobhunter.common.error.GlobalExceptionHandler;
import com.aijobhunter.common.error.ProblemDetailWriter;
import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.documentplatform.config.DocumentPlatformConfiguration;
import com.aijobhunter.profileintelligence.config.ProfileIntelligenceConfiguration;
import com.aijobhunter.resumeparser.config.ResumeParserConfiguration;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockMultipartFile;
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

@SpringBootTest(classes = ResumeParserH2IntegrationTest.TestApp.class)
@AutoConfigureMockMvc
class ResumeParserH2IntegrationTest {

    @TempDir
    static Path tempDir;

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry registry) {
        registry.add(
                "spring.datasource.url",
                () -> "jdbc:h2:mem:rp;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH");
        registry.add("spring.datasource.username", () -> "sa");
        registry.add("spring.datasource.password", () -> "");
        registry.add("spring.datasource.driver-class-name", () -> "org.h2.Driver");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        registry.add("spring.flyway.enabled", () -> "false");
        registry.add("app.documents.storage.provider", () -> "local");
        registry.add("app.documents.storage.local-root", () -> tempDir.toString());
    }

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @EntityScan(basePackages = {
            "com.aijobhunter.resumeparser.domain.model",
            "com.aijobhunter.documentplatform.domain.model",
            "com.aijobhunter.profileintelligence.domain.model"
    })
    @EnableJpaRepositories(basePackages = {
            "com.aijobhunter.resumeparser.infrastructure.persistence",
            "com.aijobhunter.documentplatform.infrastructure.persistence",
            "com.aijobhunter.profileintelligence.infrastructure.persistence"
    })
    @EnableMethodSecurity
    @Import({
        DocumentPlatformConfiguration.class,
        ProfileIntelligenceConfiguration.class,
        ResumeParserConfiguration.class,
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
                "parser@example.com",
                "n/a",
                true,
                Set.of("CANDIDATE", "MEMBER"));
        auth = authentication(new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
    }

    @Test
    void uploadThenParseThenGet() throws Exception {
        String resumeText =
                """
                Sam Candidate
                sam@example.com
                +1-555-222-3333
                Seattle, WA
                https://linkedin.com/in/sam
                https://github.com/sam

                SUMMARY
                Full-stack engineer.

                TECHNICAL SKILLS
                Java, Spring Boot, PostgreSQL

                SOFT SKILLS
                Communication, Teamwork

                EXPERIENCE
                Software Engineer at TechCorp
                Jan 2019 - Present
                Built APIs and services.

                EDUCATION
                University of Washington
                B.S. in Computer Science

                CERTIFICATIONS
                AWS Solutions Architect

                LANGUAGES
                English

                PROJECTS
                Job Board
                Spring Boot microservice

                AWARDS
                Hackathon winner

                PUBLICATIONS
                Blog on microservices

                PATENTS
                US123456

                ACHIEVEMENTS
                Promoted to senior within 2 years
                """;

        MockMultipartFile file = new MockMultipartFile(
                "file", "resume.txt", "text/plain", resumeText.getBytes(StandardCharsets.UTF_8));

        MvcResult upload = mockMvc.perform(multipart("/api/v1/documents").file(file).with(auth))
                .andExpect(status().isCreated())
                .andReturn();
        String documentId = objectMapper.readTree(upload.getResponse().getContentAsString()).get("id").asText();

        MvcResult parse = mockMvc.perform(post("/api/v1/resume-parser/parse/" + documentId)
                        .param("syncProfile", "true")
                        .with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.documentId").value(documentId))
                .andExpect(jsonPath("$.resume.fullName").value("Sam Candidate"))
                .andExpect(jsonPath("$.resume.email").value("sam@example.com"))
                .andExpect(jsonPath("$.confidenceScore").isNumber())
                .andExpect(jsonPath("$.profileId").isNotEmpty())
                .andReturn();

        JsonNode node = objectMapper.readTree(parse.getResponse().getContentAsString());
        String parseId = node.get("parseId").asText();

        mockMvc.perform(get("/api/v1/resume-parser/" + parseId).with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.parseId").value(parseId))
                .andExpect(jsonPath("$.resume.fullName").value("Sam Candidate"));
    }
}
