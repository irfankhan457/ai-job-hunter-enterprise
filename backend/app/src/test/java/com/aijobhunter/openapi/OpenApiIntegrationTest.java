package com.aijobhunter.openapi;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasKey;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.aijobhunter.support.AbstractIntegrationTest;
import com.aijobhunter.support.TestAuthHelper.AuthSession;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MvcResult;

class OpenApiIntegrationTest extends AbstractIntegrationTest {

    @Test
    void apiDocsRequiresAuthentication() throws Exception {
        mockMvc.perform(get("/v3/api-docs")).andExpect(status().isUnauthorized());
    }

    @Test
    void apiDocsContainsCorePathsAndExportsArtifact() throws Exception {
        AuthSession session = authHelper.registerOrg(mockMvc);
        MvcResult result = mockMvc.perform(get("/v3/api-docs").header(HttpHeaders.AUTHORIZATION, session.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openapi", containsString("3")))
                .andExpect(jsonPath("$.info.title").value("AI Job Hunter Enterprise API"))
                .andExpect(jsonPath("$.paths", hasKey("/api/v1/auth/login")))
                .andExpect(jsonPath("$.paths", hasKey("/api/v1/auth/register")))
                .andExpect(jsonPath("$.paths", hasKey("/api/v1/profiles/me")))
                .andExpect(jsonPath("$.paths", hasKey("/api/v1/jobs")))
                .andExpect(jsonPath("$.paths", hasKey("/api/v1/matches/run")))
                .andExpect(jsonPath("$.paths", hasKey("/api/v1/applications")))
                .andExpect(jsonPath("$.paths", hasKey("/api/v1/ai/resume/tailor")))
                .andExpect(jsonPath("$.paths", hasKey("/api/v1/notifications")))
                .andExpect(jsonPath("$.paths", hasKey("/api/v1/billing/plans")))
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth").exists())
                .andReturn();

        Path outDir = Path.of(System.getProperty("user.dir"))
                .resolve("..")
                .resolve("..")
                .resolve("docs")
                .resolve("api")
                .normalize()
                .toAbsolutePath();
        Files.createDirectories(outDir);
        Files.writeString(outDir.resolve("openapi.json"), result.getResponse().getContentAsString(), StandardCharsets.UTF_8);
    }

    @Test
    void swaggerUiRequiresAuthentication() throws Exception {
        mockMvc.perform(get("/swagger-ui/index.html")).andExpect(status().isUnauthorized());
    }
}
