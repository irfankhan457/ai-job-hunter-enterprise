package com.aijobhunter.notifications;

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

class NotificationsIntegrationTest extends AbstractIntegrationTest {

    @Test
    void applicationCreateProducesNotification() throws Exception {
        AuthSession session = authHelper.registerOrg(mockMvc);

        mockMvc.perform(put("/api/v1/profiles/me")
                        .header(HttpHeaders.AUTHORIZATION, session.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "headline":"Eng","summary":"s","location":"R",
                                  "remotePreference":"ANY","seniority":"MID",
                                  "skills":[],"experiences":[],"educations":[]
                                }
                                """))
                .andExpect(status().isOk());

        MvcResult job = mockMvc.perform(post("/api/v1/jobs")
                        .header(HttpHeaders.AUTHORIZATION, session.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title":"Engineer","company":"Co","remoteAllowed":true,"description":"Work"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        String jobId = authHelper.mapper().readTree(job.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(post("/api/v1/legacy/applications")
                        .header(HttpHeaders.AUTHORIZATION, session.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"jobId\":\"" + jobId + "\"}"))
                .andExpect(status().isCreated());

        MvcResult list = mockMvc.perform(get("/api/v1/notifications")
                        .header(HttpHeaders.AUTHORIZATION, session.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].type").value("APPLICATION_CREATED"))
                .andReturn();

        JsonNode notifications = authHelper.mapper().readTree(list.getResponse().getContentAsString());
        String id = notifications.get(0).get("id").asText();

        mockMvc.perform(post("/api/v1/notifications/" + id + "/read")
                        .header(HttpHeaders.AUTHORIZATION, session.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.read").value(true));

        mockMvc.perform(get("/api/v1/notifications/unread-count")
                        .header(HttpHeaders.AUTHORIZATION, session.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(0));
    }
}
