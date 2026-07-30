package com.aijobhunter.applications;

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
import org.springframework.test.web.servlet.MvcResult;

class ApplicationsIntegrationTest extends AbstractIntegrationTest {

    @Test
    void createTransitionEventsAndPipeline() throws Exception {
        AuthSession session = authHelper.registerOrg(mockMvc);
        String jobId = createJob(session);

        mockMvc.perform(put("/api/v1/profiles/me")
                        .header(HttpHeaders.AUTHORIZATION, session.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "headline":"Engineer","summary":"s","location":"Remote",
                                  "remotePreference":"ANY","seniority":"MID",
                                  "skills":[{"name":"Java","proficiency":"ADVANCED"}],
                                  "experiences":[],"educations":[]
                                }
                                """))
                .andExpect(status().isOk());

        // Legacy applications BC retained under /api/v1/legacy/applications (canonical: /api/v1/applications)
        MvcResult created = mockMvc.perform(post("/api/v1/legacy/applications")
                        .header(HttpHeaders.AUTHORIZATION, session.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"jobId\":\"" + jobId + "\",\"notes\":\"track\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.stage").value("SAVED"))
                .andReturn();

        String applicationId =
                authHelper.mapper().readTree(created.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(post("/api/v1/legacy/applications")
                        .header(HttpHeaders.AUTHORIZATION, session.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"jobId\":\"" + jobId + "\"}"))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/v1/legacy/applications/" + applicationId + "/transition")
                        .header(HttpHeaders.AUTHORIZATION, session.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"stage\":\"PREPARING\",\"notes\":\"prep\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stage").value("PREPARING"));

        mockMvc.perform(post("/api/v1/legacy/applications/" + applicationId + "/transition")
                        .header(HttpHeaders.AUTHORIZATION, session.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"stage\":\"OFFER\"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/v1/legacy/applications/" + applicationId + "/events")
                        .header(HttpHeaders.AUTHORIZATION, session.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].toStage").value("SAVED"))
                .andExpect(jsonPath("$[1].toStage").value("PREPARING"));

        mockMvc.perform(get("/api/v1/legacy/applications/pipeline")
                        .header(HttpHeaders.AUTHORIZATION, session.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.countsByStage.PREPARING").value(1));
    }

    private String createJob(AuthSession session) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/jobs")
                        .header(HttpHeaders.AUTHORIZATION, session.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title":"Backend Engineer",
                                  "company":"Acme",
                                  "remoteAllowed":true,
                                  "description":"Java services"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode json = authHelper.mapper().readTree(result.getResponse().getContentAsString());
        return json.get("id").asText();
    }
}
