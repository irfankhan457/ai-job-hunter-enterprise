package com.aijobhunter.flow;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.aijobhunter.support.AbstractIntegrationTest;
import com.aijobhunter.support.TestAuthHelper.AuthSession;
import com.fasterxml.jackson.databind.JsonNode;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MvcResult;

/**
 * End-to-end business flow across Gen-2 bounded contexts:
 *
 * <pre>
 * Resume Upload → Document Platform → Resume Parser → Profile Intelligence
 *   → Candidate Intelligence → Job Intelligence → Resume Optimizer → Application Management
 * </pre>
 */
class BusinessFlowIntegrationTest extends AbstractIntegrationTest {

    private static final String RESUME =
            """
            Jordan Flow
            jordan.flow@example.com
            +1-555-100-2000
            Denver, CO
            https://linkedin.com/in/jordanflow
            https://github.com/jordanflow

            SUMMARY
            Senior backend engineer building reliable Java services.

            TECHNICAL SKILLS
            Java, Spring Boot, PostgreSQL, Docker, Kubernetes, REST

            SOFT SKILLS
            Communication, Leadership

            EXPERIENCE
            Senior Backend Engineer at Acme Systems
            Jan 2019 - Present
            Delivered microservices and APIs with Java and Spring Boot.

            EDUCATION
            Colorado State University
            B.S. in Computer Science

            CERTIFICATIONS
            AWS Solutions Architect

            LANGUAGES
            English

            PROJECTS
            Job Hunter Platform
            Spring Boot multi-module SaaS

            ACHIEVEMENTS
            Reduced API latency by 30 percent
            """;

    @Test
    @DisplayName("Happy path: resume upload through application management")
    void fullBusinessFlow_happyPath() throws Exception {
        AuthSession session = authHelper.registerOrg(mockMvc);

        // 1) Document Platform — upload resume
        MockMultipartFile file = new MockMultipartFile(
                "file", "jordan-resume.txt", "text/plain", RESUME.getBytes(StandardCharsets.UTF_8));
        MvcResult upload = mockMvc.perform(multipart("/api/v1/documents")
                        .file(file)
                        .header(HttpHeaders.AUTHORIZATION, session.bearer()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.originalFileName").value("jordan-resume.txt"))
                .andExpect(jsonPath("$.contentType").value("text/plain"))
                .andReturn();
        String documentId =
                authHelper.mapper().readTree(upload.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(get("/api/v1/documents/" + documentId).header(HttpHeaders.AUTHORIZATION, session.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(documentId));

        // 2) Resume Parser — parse + sync Profile Intelligence
        MvcResult parse = mockMvc.perform(post("/api/v1/resume-parser/parse/" + documentId)
                        .param("syncProfile", "true")
                        .header(HttpHeaders.AUTHORIZATION, session.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.documentId").value(documentId))
                .andExpect(jsonPath("$.resume.fullName").value("Jordan Flow"))
                .andExpect(jsonPath("$.resume.email").value("jordan.flow@example.com"))
                .andExpect(jsonPath("$.confidenceScore").isNumber())
                .andExpect(jsonPath("$.profileId").isNotEmpty())
                .andReturn();
        JsonNode parseNode = authHelper.mapper().readTree(parse.getResponse().getContentAsString());
        String parseId = parseNode.get("parseId").asText();
        String profileId = parseNode.get("profileId").asText();

        mockMvc.perform(get("/api/v1/resume-parser/" + parseId).header(HttpHeaders.AUTHORIZATION, session.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.parseId").value(parseId));

        // 3) Profile Intelligence — canonical profile exists
        mockMvc.perform(get("/api/v1/profile/" + profileId).header(HttpHeaders.AUTHORIZATION, session.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(profileId))
                .andExpect(jsonPath("$.displayName").value("Jordan Flow"))
                .andExpect(jsonPath("$.email").value("jordan.flow@example.com"))
                .andExpect(jsonPath("$.skills").isArray())
                .andExpect(jsonPath("$.skills.length()", greaterThanOrEqualTo(1)));

        // 4) Candidate Intelligence
        MvcResult analysis = mockMvc.perform(post("/api/v1/candidate-intelligence/analyze/" + profileId)
                        .header(HttpHeaders.AUTHORIZATION, session.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.profileId").value(profileId))
                .andExpect(jsonPath("$.analysisId").isNotEmpty())
                .andExpect(jsonPath("$.normalizedSkills").isArray())
                .andExpect(jsonPath("$.careerStrengthScore").isNumber())
                .andExpect(jsonPath("$.profileQualityScore").isNumber())
                .andExpect(jsonPath("$.candidateSummary").isNotEmpty())
                .andReturn();
        String analysisId = authHelper
                .mapper()
                .readTree(analysis.getResponse().getContentAsString())
                .get("analysisId")
                .asText();
        mockMvc.perform(get("/api/v1/candidate-intelligence/" + analysisId)
                        .header(HttpHeaders.AUTHORIZATION, session.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.analysisId").value(analysisId));

        // 5) Job Intelligence — ingest + match
        String jobBody =
                """
                {
                  "title": "Senior Backend Engineer",
                  "company": "Flow Systems",
                  "location": "Remote",
                  "description": "Remote Senior Backend Engineer. 5+ years experience. Required: Java, Spring Boot, PostgreSQL, Docker, Kubernetes, REST microservices. Salary $150000 - $180000 USD.",
                  "applyUrl": "https://jobs.flow.example/backend",
                  "externalId": "flow-be-1"
                }
                """;
        MvcResult job = mockMvc.perform(post("/api/v1/job-intelligence/jobs")
                        .header(HttpHeaders.AUTHORIZATION, session.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jobBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Senior Backend Engineer"))
                .andExpect(jsonPath("$.company").value("Flow Systems"))
                .andExpect(jsonPath("$.skills").isArray())
                .andReturn();
        String jobId = authHelper.mapper().readTree(job.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(post("/api/v1/job-intelligence/match/" + profileId)
                        .header(HttpHeaders.AUTHORIZATION, session.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.profileId").value(profileId))
                .andExpect(jsonPath("$.matches").isArray())
                .andExpect(jsonPath("$.matches[0].matchScore").isNumber());

        mockMvc.perform(get("/api/v1/job-intelligence/matches/" + profileId)
                        .header(HttpHeaders.AUTHORIZATION, session.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].jobTitle").value("Senior Backend Engineer"));

        // 6) Resume Optimizer (does not mutate profile)
        MvcResult opt = mockMvc.perform(post("/api/v1/resume-optimizer/optimize/" + profileId + "/" + jobId)
                        .header(HttpHeaders.AUTHORIZATION, session.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"exportFormat\":\"MARKDOWN\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.profileId").value(profileId))
                .andExpect(jsonPath("$.jobId").value(jobId))
                .andExpect(jsonPath("$.optimizationId").isNotEmpty())
                .andExpect(jsonPath("$.scores.scoreBefore").isNumber())
                .andExpect(jsonPath("$.scores.scoreAfter").isNumber())
                .andExpect(jsonPath("$.optimizedResume").exists())
                .andExpect(jsonPath("$.changeReport.changes").isArray())
                .andExpect(jsonPath("$.exportPayload").isNotEmpty())
                .andExpect(jsonPath("$.versionNumber").value(1))
                .andReturn();
        String optimizationId = authHelper
                .mapper()
                .readTree(opt.getResponse().getContentAsString())
                .get("optimizationId")
                .asText();

        mockMvc.perform(get("/api/v1/profile/" + profileId).header(HttpHeaders.AUTHORIZATION, session.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.displayName").value("Jordan Flow"));

        mockMvc.perform(get("/api/v1/resume-optimizer/" + optimizationId)
                        .header(HttpHeaders.AUTHORIZATION, session.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.optimizationId").value(optimizationId));

        // 7) Application Management — link profile, job, optimization
        String createBody =
                """
                {
                  "profileId": "%s",
                  "jobId": "%s",
                  "resumeOptimizationId": "%s",
                  "recruiterName": "Alex Recruiter",
                  "recruiterEmail": "alex@flow.example",
                  "initialNote": "Applied after resume optimization",
                  "followUpAt": "2030-06-01T15:00:00Z"
                }
                """
                        .formatted(profileId, jobId, optimizationId);

        MvcResult app = mockMvc.perform(post("/api/v1/applications")
                        .header(HttpHeaders.AUTHORIZATION, session.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.profileId").value(profileId))
                .andExpect(jsonPath("$.jobId").value(jobId))
                .andExpect(jsonPath("$.resumeOptimizationId").value(optimizationId))
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andExpect(jsonPath("$.titleSnapshot").value("Senior Backend Engineer"))
                .andExpect(jsonPath("$.companySnapshot").value("Flow Systems"))
                .andExpect(jsonPath("$.timeline").isArray())
                .andExpect(jsonPath("$.activityHistory").isArray())
                .andReturn();
        String applicationId =
                authHelper.mapper().readTree(app.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(put("/api/v1/applications/" + applicationId + "/status")
                        .header(HttpHeaders.AUTHORIZATION, session.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                {
                                  "status": "APPLIED",
                                  "reason": "Submitted optimized resume",
                                  "note": "Linked optimization version"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPLIED"))
                .andExpect(jsonPath("$.statusVersion").value(2))
                .andExpect(jsonPath("$.appliedAt").isNotEmpty());

        mockMvc.perform(get("/api/v1/applications/" + applicationId).header(HttpHeaders.AUTHORIZATION, session.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resumeOptimizationId").value(optimizationId));

        mockMvc.perform(get("/api/v1/applications/profile/" + profileId)
                        .header(HttpHeaders.AUTHORIZATION, session.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(applicationId));

        mockMvc.perform(get("/api/v1/applications/dashboard").header(HttpHeaders.AUTHORIZATION, session.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalApplications", greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.countsByStatus.APPLIED", greaterThanOrEqualTo(1)));
    }

    @Test
    @DisplayName("Missing resources return 404; invalid UUID path returns 400")
    void missingAndInvalidIds() throws Exception {
        AuthSession session = authHelper.registerOrg(mockMvc);
        String missing = "00000000-0000-0000-0000-000000000099";

        mockMvc.perform(get("/api/v1/documents/" + missing).header(HttpHeaders.AUTHORIZATION, session.bearer()))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/v1/resume-parser/parse/" + missing)
                        .header(HttpHeaders.AUTHORIZATION, session.bearer()))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/v1/candidate-intelligence/analyze/" + missing)
                        .header(HttpHeaders.AUTHORIZATION, session.bearer()))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/v1/resume-optimizer/optimize/" + missing + "/" + missing)
                        .header(HttpHeaders.AUTHORIZATION, session.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/v1/applications/" + missing).header(HttpHeaders.AUTHORIZATION, session.bearer()))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/v1/documents/not-a-uuid").header(HttpHeaders.AUTHORIZATION, session.bearer()))
                .andExpect(status().isBadRequest());
    }
}
