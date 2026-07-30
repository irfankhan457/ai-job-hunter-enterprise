package com.aijobhunter.ai;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.aijobhunter.support.AbstractIntegrationTest;
import com.aijobhunter.support.TestAuthHelper.AuthSession;
import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MvcResult;

@TestPropertySource(properties = "app.ai.enabled=true")
class AiIntegrationTest extends AbstractIntegrationTest {

    @Test
    void generateAcceptAndUsage() throws Exception {
        AuthSession session = authHelper.registerOrg(mockMvc);

        MvcResult profileResult = mockMvc.perform(put("/api/v1/profiles/me")
                        .header(HttpHeaders.AUTHORIZATION, session.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "headline":"Senior Java Engineer",
                                  "summary":"Backend",
                                  "location":"Remote",
                                  "remotePreference":"REMOTE",
                                  "seniority":"SENIOR",
                                  "skills":[{"name":"Java","proficiency":"EXPERT"}],
                                  "experiences":[],
                                  "educations":[],
                                  "resumeText":"Java Spring"
                                }
                                """))
                .andExpect(status().isOk())
                .andReturn();
        String profileId =
                authHelper.mapper().readTree(profileResult.getResponse().getContentAsString()).get("id").asText();

        MvcResult jobResult = mockMvc.perform(post("/api/v1/jobs")
                        .header(HttpHeaders.AUTHORIZATION, session.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title":"Java Engineer",
                                  "company":"Acme",
                                  "remoteAllowed":true,
                                  "description":"Java Spring services"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        String jobId = authHelper.mapper().readTree(jobResult.getResponse().getContentAsString()).get("id").asText();

        MvcResult docResult = mockMvc.perform(post("/api/v1/ai/resume/tailor")
                        .header(HttpHeaders.AUTHORIZATION, session.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "profileId":"%s",
                                  "jobId":"%s",
                                  "profileContext":"Java engineer",
                                  "jobContext":"Java Spring role",
                                  "instructions":"Be concise"
                                }
                                """.formatted(profileId, jobId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andExpect(jsonPath("$.content").isNotEmpty())
                .andReturn();

        JsonNode doc = authHelper.mapper().readTree(docResult.getResponse().getContentAsString());
        String docId = doc.get("id").asText();

        mockMvc.perform(post("/api/v1/ai/documents/" + docId + "/accept")
                        .header(HttpHeaders.AUTHORIZATION, session.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACCEPTED"));

        mockMvc.perform(get("/api/v1/ai/usage").header(HttpHeaders.AUTHORIZATION, session.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokensUsedThisMonth").value(org.hamcrest.Matchers.greaterThan(0)));
    }
}
