package com.aijobhunter.profile;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.aijobhunter.support.AbstractIntegrationTest;
import com.aijobhunter.support.TestAuthHelper.AuthSession;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

class ProfileIntegrationTest extends AbstractIntegrationTest {

    @Test
    void getAndUpsertProfile() throws Exception {
        AuthSession session = authHelper.registerOrg(mockMvc);

        mockMvc.perform(get("/api/v1/profiles/me").header(HttpHeaders.AUTHORIZATION, session.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").isNotEmpty());

        mockMvc.perform(put("/api/v1/profiles/me")
                        .header(HttpHeaders.AUTHORIZATION, session.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "headline":"Senior Java Engineer",
                                  "summary":"Backend specialist",
                                  "location":"Remote",
                                  "remotePreference":"REMOTE",
                                  "seniority":"SENIOR",
                                  "desiredSalaryMin":140000,
                                  "desiredSalaryMax":180000,
                                  "salaryCurrency":"USD",
                                  "resumeText":"Java Spring Boot",
                                  "skills":[{"name":"Java","proficiency":"EXPERT"}],
                                  "experiences":[{
                                    "title":"Engineer","company":"Acme","current":true,"description":"Built APIs"
                                  }],
                                  "educations":[{
                                    "institution":"MIT","degree":"BS","fieldOfStudy":"CS"
                                  }]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.headline").value("Senior Java Engineer"))
                .andExpect(jsonPath("$.skills[0].name").value("Java"))
                .andExpect(jsonPath("$.experiences[0].company").value("Acme"))
                .andExpect(jsonPath("$.educations[0].institution").value("MIT"));

        mockMvc.perform(get("/api/v1/profiles/me")).andExpect(status().isUnauthorized());
    }
}
