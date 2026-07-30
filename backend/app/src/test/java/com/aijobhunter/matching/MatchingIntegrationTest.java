package com.aijobhunter.matching;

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

class MatchingIntegrationTest extends AbstractIntegrationTest {

    @Test
    void runListAndUpdateStatus() throws Exception {
        AuthSession session = authHelper.registerOrg(mockMvc);
        seedProfileAndJob(session);

        mockMvc.perform(post("/api/v1/matches/run")
                        .header(HttpHeaders.AUTHORIZATION, session.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"minScore\":0,\"includeLlmExplanation\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.matchCount").value(1))
                .andExpect(jsonPath("$.matches[0].score").isNumber());

        MvcResult list = mockMvc.perform(get("/api/v1/matches").header(HttpHeaders.AUTHORIZATION, session.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].jobTitle").value("Senior Java Engineer"))
                .andReturn();

        JsonNode matches = authHelper.mapper().readTree(list.getResponse().getContentAsString());
        String matchId = matches.get(0).get("id").asText();

        mockMvc.perform(put("/api/v1/matches/" + matchId + "/status")
                        .header(HttpHeaders.AUTHORIZATION, session.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"SAVED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SAVED"));
    }

    private void seedProfileAndJob(AuthSession session) throws Exception {
        mockMvc.perform(putProfile(session)).andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/jobs")
                        .header(HttpHeaders.AUTHORIZATION, session.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title":"Senior Java Engineer",
                                  "company":"Acme",
                                  "location":"Remote",
                                  "remoteAllowed":true,
                                  "seniority":"SENIOR",
                                  "description":"Java Spring Boot PostgreSQL services",
                                  "skillsText":"Java, Spring Boot, PostgreSQL"
                                }
                                """))
                .andExpect(status().isCreated());
    }

    private org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder putProfile(AuthSession session) {
        return org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/api/v1/profiles/me")
                .header(HttpHeaders.AUTHORIZATION, session.bearer())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "headline":"Senior Java Engineer",
                          "summary":"Backend",
                          "location":"Remote",
                          "remotePreference":"REMOTE",
                          "seniority":"SENIOR",
                          "desiredSalaryMin":140000,
                          "desiredSalaryMax":180000,
                          "salaryCurrency":"USD",
                          "resumeText":"Java Spring Boot PostgreSQL",
                          "skills":[
                            {"name":"Java","proficiency":"EXPERT"},
                            {"name":"Spring Boot","proficiency":"ADVANCED"},
                            {"name":"PostgreSQL","proficiency":"ADVANCED"}
                          ],
                          "experiences":[],
                          "educations":[]
                        }
                        """);
    }
}
