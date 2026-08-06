package com.aijobhunter.coverletterintelligence.infrastructure.web;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.aijobhunter.common.ddd.DomainEventPublisher;
import com.aijobhunter.common.error.GlobalExceptionHandler;
import com.aijobhunter.common.error.ProblemDetailWriter;
import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.coverletterintelligence.application.mapper.CoverLetterMapper;
import com.aijobhunter.coverletterintelligence.application.pipeline.CoverLetterGenerationEngine;
import com.aijobhunter.coverletterintelligence.application.pipeline.CoverLetterOptimizationEngine;
import com.aijobhunter.coverletterintelligence.application.pipeline.CoverLetterReviewEngine;
import com.aijobhunter.coverletterintelligence.application.port.acl.ApplicationQueryPort;
import com.aijobhunter.coverletterintelligence.application.port.acl.ApplicationSnapshot;
import com.aijobhunter.coverletterintelligence.application.port.acl.CompanyQueryPort;
import com.aijobhunter.coverletterintelligence.application.port.acl.CompanySnapshot;
import com.aijobhunter.coverletterintelligence.application.port.acl.CoverLetterAIPort;
import com.aijobhunter.coverletterintelligence.application.port.acl.CoverLetterAIPort.CoverLetterEnrichment;
import com.aijobhunter.coverletterintelligence.application.port.acl.CoverLetterAIPort.CoverLetterOptimizationEnrichment;
import com.aijobhunter.coverletterintelligence.application.port.acl.CoverLetterAIPort.CoverLetterReviewEnrichment;
import com.aijobhunter.coverletterintelligence.application.port.acl.JobQueryPort;
import com.aijobhunter.coverletterintelligence.application.port.acl.JobSnapshot;
import com.aijobhunter.coverletterintelligence.application.port.acl.ProfileQueryPort;
import com.aijobhunter.coverletterintelligence.application.port.acl.ProfileSnapshot;
import com.aijobhunter.coverletterintelligence.application.service.CoverLetterApplicationService;
import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterTemplate;
import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterVersion;
import com.aijobhunter.coverletterintelligence.domain.model.Language;
import com.aijobhunter.coverletterintelligence.domain.model.TemplateType;
import com.aijobhunter.coverletterintelligence.domain.model.Tone;
import com.aijobhunter.coverletterintelligence.infrastructure.persistence.CoverLetterAuditRepositoryAdapter;
import com.aijobhunter.coverletterintelligence.infrastructure.persistence.CoverLetterIdempotencyRepositoryAdapter;
import com.aijobhunter.coverletterintelligence.infrastructure.persistence.CoverLetterOptimizationRepositoryAdapter;
import com.aijobhunter.coverletterintelligence.infrastructure.persistence.CoverLetterRepositoryAdapter;
import com.aijobhunter.coverletterintelligence.infrastructure.persistence.CoverLetterRetentionRepositoryAdapter;
import com.aijobhunter.coverletterintelligence.infrastructure.persistence.CoverLetterReviewRepositoryAdapter;
import com.aijobhunter.coverletterintelligence.infrastructure.persistence.CoverLetterVersionRepositoryAdapter;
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

@SpringBootTest(classes = CoverLetterApiH2IntegrationTest.TestApp.class)
@AutoConfigureMockMvc
@TestPropertySource(
        properties = {
            "spring.application.name=cover-letter-intelligence-api-h2",
            "spring.main.allow-bean-definition-overriding=true"
        })
class CoverLetterApiH2IntegrationTest {

    static final UUID PROFILE_ID = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
    static final UUID JOB_ID = UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb");
    static final UUID COMPANY_ID = UUID.fromString("cccccccc-cccc-cccc-cccc-cccccccccccc");

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry registry) {
        registry.add(
                "spring.datasource.url",
                () -> "jdbc:h2:mem:clapi;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH");
        registry.add("spring.datasource.username", () -> "sa");
        registry.add("spring.datasource.password", () -> "");
        registry.add("spring.datasource.driver-class-name", () -> "org.h2.Driver");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        registry.add("spring.flyway.enabled", () -> "false");
    }

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @EntityScan(basePackages = "com.aijobhunter.coverletterintelligence.domain.model")
    @EnableJpaRepositories(basePackages = "com.aijobhunter.coverletterintelligence.infrastructure.persistence")
    @EnableMethodSecurity
    @ComponentScan(
            basePackageClasses = {
                CoverLetterApplicationService.class,
                CoverLetterMapper.class,
                CoverLetterGenerationEngine.class,
                CoverLetterOptimizationEngine.class,
                CoverLetterReviewEngine.class,
                CoverLetterController.class,
                CoverLetterRepositoryAdapter.class,
                CoverLetterVersionRepositoryAdapter.class,
                CoverLetterAuditRepositoryAdapter.class,
                CoverLetterOptimizationRepositoryAdapter.class,
                CoverLetterReviewRepositoryAdapter.class,
                CoverLetterIdempotencyRepositoryAdapter.class,
                CoverLetterRetentionRepositoryAdapter.class
            },
            excludeFilters = {
                @ComponentScan.Filter(
                        type = FilterType.REGEX,
                        pattern =
                                "com\\.aijobhunter\\.coverletterintelligence\\.infrastructure\\.(profile|job|company|application|ai)\\..*"),
                @ComponentScan.Filter(type = FilterType.REGEX, pattern = ".*H2IntegrationTest(\\$.*)?")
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
            };
        }

        @Bean
        CoverLetterAIPort coverLetterAIPort() {
            return new CoverLetterAIPort() {
                @Override
                public CoverLetterEnrichment enrich(String deterministicDraftJson) {
                    return new CoverLetterEnrichment(
                            Optional.of("Dear Acme Corp Hiring Team,"),
                            Optional.of("I am writing with enthusiasm about Backend Engineer at Acme Corp."),
                            Optional.of("I bring six years of professional experience as an Engineer."),
                            Optional.of("My profile demonstrates direct overlap including Java."),
                            Optional.of("Highlights grounded in my profile include six years of experience."),
                            Optional.of("I am particularly interested in contributing at Acme Corp."),
                            Optional.of("Thank you for considering my application.\n\nSincerely,\nAlex"),
                            0.8,
                            "stub",
                            "cover.letter.generate",
                            "1.0.0",
                            "req-h2-gen",
                            50,
                            "ai.cover.letter.enrich provider=stub");
                }

                @Override
                public CoverLetterOptimizationEnrichment optimize(String optimizationContextJson) {
                    return new CoverLetterOptimizationEnrichment(
                            Optional.of(
                                    "Dear Acme Corp Hiring Team,\n\n"
                                            + "I am writing with refined wording about Backend Engineer at Acme Corp. "
                                            + "I bring Java and Spring experience as an Engineer.\n\n"
                                            + "Thank you for considering my application.\n\nSincerely,\nAlex"),
                            0.82,
                            "stub",
                            "cover.letter.optimize",
                            "1.0.0",
                            "req-h2-opt",
                            40,
                            "ai.cover.letter.optimize provider=stub");
                }

                @Override
                public CoverLetterReviewEnrichment review(String reviewContextJson) {
                    return new CoverLetterReviewEnrichment(
                            Optional.of(
                                    "Deterministic ATS scoring indicates strong company alignment with room to "
                                            + "improve keyword density for remaining job skills."),
                            0.8,
                            "stub",
                            "cover.letter.review",
                            "1.0.0",
                            "req-h2-rev",
                            28,
                            "ai.cover.letter.review provider=stub");
                }
            };
        }

        @Bean
        ProfileQueryPort profileQueryPort() {
            return new ProfileQueryPort() {
                @Override
                public Optional<ProfileSnapshot> findProfile(UserPrincipal principal, UUID profileId) {
                    return profileId.equals(PROFILE_ID)
                            ? Optional.of(
                                    new ProfileSnapshot(PROFILE_ID, "Alex", "Engineer", 6, List.of("Java", "Spring")))
                            : Optional.empty();
                }

                @Override
                public Optional<ProfileSnapshot> findMyProfile(UserPrincipal principal) {
                    return Optional.of(
                            new ProfileSnapshot(PROFILE_ID, "Alex", "Engineer", 6, List.of("Java", "Spring")));
                }
            };
        }

        @Bean
        JobQueryPort jobQueryPort() {
            return (tenantId, jobId) -> jobId.equals(JOB_ID)
                    ? Optional.of(new JobSnapshot(JOB_ID, "Backend Engineer", "Acme", List.of("Java", "Spring")))
                    : Optional.empty();
        }

        @Bean
        CompanyQueryPort companyQueryPort() {
            return (principal, companyId) -> companyId.equals(COMPANY_ID)
                    ? Optional.of(new CompanySnapshot(COMPANY_ID, "Acme Corp", "acme.com", "Software"))
                    : Optional.empty();
        }

        @Bean
        ApplicationQueryPort applicationQueryPort() {
            return (principal, applicationId) -> Optional.of(
                    new ApplicationSnapshot(applicationId, PROFILE_ID, JOB_ID, "APPLIED"));
        }
    }

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    CoverLetterRepositoryAdapter repository;

    @Autowired
    CoverLetterVersionRepositoryAdapter versionRepository;

    @Autowired
    CoverLetterAuditRepositoryAdapter auditRepository;

    RequestPostProcessor auth;
    UUID tenantId;
    UUID userId;

    @BeforeEach
    void setUp() {
        tenantId = UUID.randomUUID();
        userId = UUID.randomUUID();
        UserPrincipal principal =
                new UserPrincipal(userId, tenantId, "cl@example.com", "n/a", true, Set.of("CANDIDATE", "MEMBER"));
        auth = authentication(new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
    }

    @Test
    void workspaceLifecycleVersionsAndDashboard() throws Exception {
        CoverLetterTemplate template = repository.saveTemplate(new CoverLetterTemplate(
                null, tenantId, userId, "Tech Default", TemplateType.TECH, "Dear {{company}}, ...", false));

        String createBody = objectMapper.writeValueAsString(Map.of(
                "title", "Acme Backend Letter",
                "profileId", PROFILE_ID.toString(),
                "jobId", JOB_ID.toString(),
                "companyId", COMPANY_ID.toString(),
                "tone", "PROFESSIONAL",
                "language", "EN",
                "targetLength", "MEDIUM",
                "templateId", template.getId().toString()));

        MvcResult created = mockMvc.perform(post("/api/v1/cover-letter-intelligence/workspaces")
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Acme Backend Letter"))
                .andExpect(jsonPath("$.profileId").value(PROFILE_ID.toString()))
                .andExpect(jsonPath("$.jobId").value(JOB_ID.toString()))
                .andExpect(jsonPath("$.companyId").value(COMPANY_ID.toString()))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.templateId").value(template.getId().toString()))
                .andExpect(jsonPath("$.profileDisplayName").value("Alex"))
                .andExpect(jsonPath("$.jobTitle").value("Backend Engineer"))
                .andExpect(jsonPath("$.companyName").value("Acme Corp"))
                .andReturn();

        String id = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asText();
        UUID workspaceId = UUID.fromString(id);

        CoverLetterVersion v1 = versionRepository.save(new CoverLetterVersion(
                null,
                tenantId,
                workspaceId,
                1,
                "Dear Hiring Manager,\nI am applying...",
                Tone.PROFESSIONAL,
                Language.EN));

        mockMvc.perform(get("/api/v1/cover-letter-intelligence/workspaces").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(id));

        mockMvc.perform(get("/api/v1/cover-letter-intelligence/workspaces/" + id).with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.versionCount").value(1));

        mockMvc.perform(put("/api/v1/cover-letter-intelligence/workspaces/" + id)
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "title", "Updated Letter",
                                "tone", "CONFIDENT",
                                "targetLength", "SHORT"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Letter"))
                .andExpect(jsonPath("$.tone").value("CONFIDENT"));

        mockMvc.perform(get("/api/v1/cover-letter-intelligence/workspaces/" + id + "/versions").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(v1.getId().toString()))
                .andExpect(jsonPath("$[0].versionNumber").value(1));

        mockMvc.perform(get("/api/v1/cover-letter-intelligence/workspaces/"
                        + id
                        + "/versions/"
                        + v1.getId()).with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.body").value("Dear Hiring Manager,\nI am applying..."));

        mockMvc.perform(get("/api/v1/cover-letter-intelligence/templates").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Tech Default"));

        mockMvc.perform(get("/api/v1/cover-letter-intelligence/dashboard").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.workspaceCount").value(1))
                .andExpect(jsonPath("$.activeWorkspaceCount").value(1))
                .andExpect(jsonPath("$.totalVersions").value(1))
                .andExpect(jsonPath("$.profileDisplayName").value("Alex"));

        mockMvc.perform(delete("/api/v1/cover-letter-intelligence/workspaces/" + id).with(auth))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/cover-letter-intelligence/workspaces/" + id).with(auth))
                .andExpect(status().isNotFound());
    }

    @Test
    void generateRegenerateAndListGenerated() throws Exception {
        String createBody = objectMapper.writeValueAsString(Map.of(
                "title", "AI Letter",
                "profileId", PROFILE_ID.toString(),
                "jobId", JOB_ID.toString(),
                "companyId", COMPANY_ID.toString(),
                "tone", "PROFESSIONAL",
                "language", "EN"));

        MvcResult created = mockMvc.perform(post("/api/v1/cover-letter-intelligence/workspaces")
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andReturn();
        String id = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asText();

        MvcResult gen = mockMvc.perform(post("/api/v1/cover-letter-intelligence/workspaces/" + id + "/generate")
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.versionNumber").value(1))
                .andExpect(jsonPath("$.source").value("AI"))
                .andExpect(jsonPath("$.mode").value("AI_ENRICHED"))
                .andExpect(jsonPath("$.body").value(org.hamcrest.Matchers.containsString("Dear Acme Corp Hiring Team")))
                .andExpect(jsonPath("$.generation.promptName").value("cover.letter.generate"))
                .andExpect(jsonPath("$.generation.promptVersion").value("1.0.0"))
                .andExpect(jsonPath("$.generation.providerId").value("stub"))
                .andExpect(jsonPath("$.generation.requestId").value("req-h2-gen"))
                .andReturn();

        String versionId =
                objectMapper.readTree(gen.getResponse().getContentAsString()).get("versionId").asText();

        mockMvc.perform(get("/api/v1/cover-letter-intelligence/workspaces/" + id + "/generated").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].versionId").value(versionId));

        mockMvc.perform(get("/api/v1/cover-letter-intelligence/workspaces/"
                        + id
                        + "/generated/"
                        + versionId).with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.generation.promptVersion").value("1.0.0"))
                .andExpect(jsonPath("$.source").value("AI"));

        mockMvc.perform(post("/api/v1/cover-letter-intelligence/workspaces/" + id + "/regenerate")
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("tone", "CONFIDENT"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.versionNumber").value(2))
                .andExpect(jsonPath("$.parentVersionId").value(versionId))
                .andExpect(jsonPath("$.source").value("AI"))
                .andExpect(jsonPath("$.generation.promptName").value("cover.letter.generate"))
                .andExpect(jsonPath("$.generation.promptVersion").value("1.0.0"));

        mockMvc.perform(get("/api/v1/cover-letter-intelligence/workspaces/" + id + "/generated").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        mockMvc.perform(get("/api/v1/cover-letter-intelligence/workspaces/" + id + "/versions").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        // audit persisted for both generate + regenerate
        var audits = auditRepository.listByWorkspace(tenantId, UUID.fromString(id));
        org.junit.jupiter.api.Assertions.assertEquals(2, audits.size());
        org.junit.jupiter.api.Assertions.assertEquals("1.0.0", audits.get(0).getPromptVersion());
        org.junit.jupiter.api.Assertions.assertEquals("cover.letter.generate", audits.get(0).getPromptName());
    }

    @Test
    void optimizeQualityComparisonAndHistory() throws Exception {
        String createBody = objectMapper.writeValueAsString(Map.of(
                "title", "Opt Letter",
                "profileId", PROFILE_ID.toString(),
                "jobId", JOB_ID.toString(),
                "companyId", COMPANY_ID.toString(),
                "tone", "PROFESSIONAL",
                "language", "EN"));

        MvcResult created = mockMvc.perform(post("/api/v1/cover-letter-intelligence/workspaces")
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andReturn();
        String id = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(post("/api/v1/cover-letter-intelligence/workspaces/" + id + "/generate")
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/cover-letter-intelligence/workspaces/" + id + "/quality").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.overallQuality").isNumber())
                .andExpect(jsonPath("$.jobAlignment").isNumber())
                .andExpect(jsonPath("$.skillCoverage").isNumber())
                .andExpect(jsonPath("$.atsCompatibility").isNumber());

        mockMvc.perform(post("/api/v1/cover-letter-intelligence/workspaces/" + id + "/optimize")
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("applyWording", true))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.promptName").value("cover.letter.optimize"))
                .andExpect(jsonPath("$.promptVersion").value("1.0.0"))
                .andExpect(jsonPath("$.providerId").value("stub"))
                .andExpect(jsonPath("$.requestId").value("req-h2-opt"))
                .andExpect(jsonPath("$.mode").value("AI_OPTIMIZED"))
                .andExpect(jsonPath("$.quality.overallQuality").isNumber())
                .andExpect(jsonPath("$.suggestions").isArray())
                .andExpect(jsonPath("$.resultVersionId").isNotEmpty());

        mockMvc.perform(get("/api/v1/cover-letter-intelligence/workspaces/" + id + "/comparison").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.baseVersionId").isNotEmpty())
                .andExpect(jsonPath("$.targetVersionId").isNotEmpty())
                .andExpect(jsonPath("$.improvementScore").isNumber())
                .andExpect(jsonPath("$.qualityDelta").isNumber());

        mockMvc.perform(get("/api/v1/cover-letter-intelligence/workspaces/" + id + "/optimization-history")
                        .with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(1))
                .andExpect(jsonPath("$.items[0].promptVersion").value("1.0.0"))
                .andExpect(jsonPath("$.items[0].promptName").value("cover.letter.optimize"));
    }

    @Test
    void reviewApproveExportMetadataAndImmutableFinal() throws Exception {
        String createBody = objectMapper.writeValueAsString(Map.of(
                "title", "Review Letter",
                "profileId", PROFILE_ID.toString(),
                "jobId", JOB_ID.toString(),
                "companyId", COMPANY_ID.toString(),
                "tone", "PROFESSIONAL",
                "language", "EN"));

        MvcResult created = mockMvc.perform(post("/api/v1/cover-letter-intelligence/workspaces")
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andReturn();
        String id = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(post("/api/v1/cover-letter-intelligence/workspaces/" + id + "/generate")
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/cover-letter-intelligence/workspaces/" + id + "/review")
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "reviewType", "COMPREHENSIVE",
                                "decision", "COMMENT",
                                "rating", 4,
                                "includeAiExplanation", true))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.promptName").value("cover.letter.review"))
                .andExpect(jsonPath("$.promptVersion").value("1.0.0"))
                .andExpect(jsonPath("$.mode").value("AI_REVIEWED"))
                .andExpect(jsonPath("$.findings").isArray());

        mockMvc.perform(get("/api/v1/cover-letter-intelligence/workspaces/" + id + "/ats").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.overallAtsScore").isNumber())
                .andExpect(jsonPath("$.keywordDensity").isNumber())
                .andExpect(jsonPath("$.promptVersion").value("1.0.0"));

        mockMvc.perform(get("/api/v1/cover-letter-intelligence/workspaces/" + id + "/reviews").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(post("/api/v1/cover-letter-intelligence/workspaces/" + id + "/approve")
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("reason", "Ready to send", "rating", 5))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"))
                .andExpect(jsonPath("$.finalVersionId").isNotEmpty())
                .andExpect(jsonPath("$.approvalReason").value("Ready to send"));

        mockMvc.perform(get("/api/v1/cover-letter-intelligence/workspaces/" + id + "/final").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));

        mockMvc.perform(get("/api/v1/cover-letter-intelligence/workspaces/" + id + "/export-metadata").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pdfFilename").value(org.hamcrest.Matchers.endsWith(".pdf")))
                .andExpect(jsonPath("$.docxFilename").value(org.hamcrest.Matchers.endsWith(".docx")))
                .andExpect(jsonPath("$.exportChecksum").isNotEmpty())
                .andExpect(jsonPath("$.status").value("APPROVED"));

        // approved workspace cannot generate new versions (immutable finalization)
        mockMvc.perform(post("/api/v1/cover-letter-intelligence/workspaces/" + id + "/generate")
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectWorkflow() throws Exception {
        String createBody = objectMapper.writeValueAsString(Map.of(
                "title", "Reject Letter",
                "profileId", PROFILE_ID.toString(),
                "jobId", JOB_ID.toString(),
                "tone", "PROFESSIONAL",
                "language", "EN"));

        MvcResult created = mockMvc.perform(post("/api/v1/cover-letter-intelligence/workspaces")
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andReturn();
        String id = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(post("/api/v1/cover-letter-intelligence/workspaces/" + id + "/generate")
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/cover-letter-intelligence/workspaces/" + id + "/reject")
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("reason", "Too generic", "rating", 2))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.decision").value("REJECT"));

        mockMvc.perform(get("/api/v1/cover-letter-intelligence/workspaces/" + id).with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REJECTED"));
    }

    @Test
    void paginationAndIdempotency() throws Exception {
        String createBody = objectMapper.writeValueAsString(Map.of(
                "title", "Page Letter",
                "profileId", PROFILE_ID.toString(),
                "jobId", JOB_ID.toString(),
                "tone", "PROFESSIONAL",
                "language", "EN"));

        MvcResult created = mockMvc.perform(post("/api/v1/cover-letter-intelligence/workspaces")
                        .with(auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andReturn();
        String id = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(get("/api/v1/cover-letter-intelligence/workspaces")
                        .param("page", "0")
                        .param("size", "10")
                        .with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements").value(1));

        // unpaged remains array (backward compatible)
        mockMvc.perform(get("/api/v1/cover-letter-intelligence/workspaces").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(id));

        MvcResult gen1 = mockMvc.perform(post("/api/v1/cover-letter-intelligence/workspaces/" + id + "/generate")
                        .with(auth)
                        .header("Idempotency-Key", "idem-gen-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isCreated())
                .andReturn();
        String versionId =
                objectMapper.readTree(gen1.getResponse().getContentAsString()).get("versionId").asText();

        MvcResult gen2 = mockMvc.perform(post("/api/v1/cover-letter-intelligence/workspaces/" + id + "/generate")
                        .with(auth)
                        .header("Idempotency-Key", "idem-gen-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isCreated())
                .andReturn();
        String versionId2 =
                objectMapper.readTree(gen2.getResponse().getContentAsString()).get("versionId").asText();
        org.junit.jupiter.api.Assertions.assertEquals(versionId, versionId2);

        mockMvc.perform(get("/api/v1/cover-letter-intelligence/workspaces/" + id + "/versions")
                        .param("page", "0")
                        .param("size", "5")
                        .param("sort", "versionNumber,desc")
                        .with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.totalElements").value(1));

        mockMvc.perform(get("/api/v1/cover-letter-intelligence/dashboard").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalVersions").value(1));
    }
}
