package com.aijobhunter.support;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@Component // also @Import'ed from AbstractIntegrationTest for test-classpath scanning
public class TestAuthHelper {

    private static final AtomicInteger SEQ = new AtomicInteger(1);

    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

    public record AuthSession(String accessToken, String refreshToken, String email, String slug) {
        public String bearer() {
            return "Bearer " + accessToken;
        }
    }

    public AuthSession registerOrg(MockMvc mockMvc) throws Exception {
        int n = SEQ.getAndIncrement();
        String slug = "org-" + n + "-" + UUID.randomUUID().toString().substring(0, 8);
        String email = "user" + n + "@" + slug + ".test";
        String body = """
                {
                  "organizationName": "Org %d",
                  "organizationSlug": "%s",
                  "fullName": "User %d",
                  "email": "%s",
                  "password": "SecurePass1!"
                }
                """.formatted(n, slug, n, email);

        MvcResult result = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return new AuthSession(
                json.get("accessToken").asText(),
                json.get("refreshToken").asText(),
                email,
                slug);
    }

    public AuthSession login(MockMvc mockMvc, String email, String password) throws Exception {
        String body = """
                {"email":"%s","password":"%s"}
                """.formatted(email, password);
        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return new AuthSession(
                json.get("accessToken").asText(),
                json.get("refreshToken").asText(),
                email,
                null);
    }

    public ObjectMapper mapper() {
        return objectMapper;
    }
}
