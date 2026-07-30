package com.aijobhunter.billing;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.aijobhunter.support.AbstractIntegrationTest;
import com.aijobhunter.support.TestAuthHelper.AuthSession;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

class BillingIntegrationTest extends AbstractIntegrationTest {

    @Test
    void plansSubscriptionAndChangePlan() throws Exception {
        AuthSession session = authHelper.registerOrg(mockMvc);

        mockMvc.perform(get("/api/v1/billing/plans").header(HttpHeaders.AUTHORIZATION, session.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.code=='free')]").exists())
                .andExpect(jsonPath("$[?(@.code=='pro')]").exists());

        mockMvc.perform(get("/api/v1/billing/subscription").header(HttpHeaders.AUTHORIZATION, session.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.planCode").value("free"));

        mockMvc.perform(post("/api/v1/billing/subscription/change-plan")
                        .header(HttpHeaders.AUTHORIZATION, session.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"planCode\":\"pro\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.planCode").value("pro"));
    }
}
