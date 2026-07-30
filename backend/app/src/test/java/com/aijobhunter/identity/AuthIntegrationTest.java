package com.aijobhunter.identity;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.aijobhunter.support.AbstractIntegrationTest;
import com.aijobhunter.support.TestAuthHelper.AuthSession;
import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

class AuthIntegrationTest extends AbstractIntegrationTest {

    @Test
    void registerLoginRefreshLogoutAndMe() throws Exception {
        AuthSession session = authHelper.registerOrg(mockMvc);

        mockMvc.perform(get("/api/v1/me").header(HttpHeaders.AUTHORIZATION, session.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(session.email()))
                .andExpect(jsonPath("$.roles", hasItem("ORG_OWNER")));

        mockMvc.perform(patch("/api/v1/me")
                        .header(HttpHeaders.AUTHORIZATION, session.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"Ada Updated\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Ada Updated"));

        AuthSession login = authHelper.login(mockMvc, session.email(), "SecurePass1!");

        MvcResult refresh = mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + login.refreshToken() + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andReturn();

        JsonNode refreshJson = authHelper.mapper().readTree(refresh.getResponse().getContentAsString());
        String newRefresh = refreshJson.get("refreshToken").asText();

        mockMvc.perform(post("/api/v1/auth/logout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + newRefresh + "\"}"))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + newRefresh + "\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rejectsDuplicateEmailAndBadLogin() throws Exception {
        AuthSession session = authHelper.registerOrg(mockMvc);
        String body = """
                {
                  "organizationName": "Other",
                  "organizationSlug": "other-%s",
                  "fullName": "Other",
                  "email": "%s",
                  "password": "SecurePass1!"
                }
                """.formatted(System.nanoTime(), session.email());
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + session.email() + "\",\"password\":\"wrong-password\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void tenantIsolation_otherTenantCannotReadJobs() throws Exception {
        AuthSession a = authHelper.registerOrg(mockMvc);
        AuthSession b = authHelper.registerOrg(mockMvc);

        mockMvc.perform(post("/api/v1/jobs")
                        .header(HttpHeaders.AUTHORIZATION, a.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title":"Secret Role",
                                  "company":"A Corp",
                                  "remoteAllowed":true,
                                  "description":"Confidential Java role"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/jobs?q=Secret")
                        .header(HttpHeaders.AUTHORIZATION, b.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(0));

        mockMvc.perform(get("/api/v1/org/members")).andExpect(status().isUnauthorized());
    }
}
