package com.aijobhunter.jobs;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.aijobhunter.support.AbstractIntegrationTest;
import com.aijobhunter.support.TestAuthHelper.AuthSession;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

class JobsIntegrationTest extends AbstractIntegrationTest {

    @Test
    void createImportSearchAndSources() throws Exception {
        AuthSession session = authHelper.registerOrg(mockMvc);

        mockMvc.perform(post("/api/v1/jobs")
                        .header(HttpHeaders.AUTHORIZATION, session.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title":"Platform Engineer",
                                  "company":"Acme",
                                  "location":"Remote",
                                  "remoteAllowed":true,
                                  "description":"Kubernetes and Java platform work",
                                  "skillsText":"Java,Kubernetes"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Platform Engineer"));

        mockMvc.perform(post("/api/v1/jobs/import")
                        .header(HttpHeaders.AUTHORIZATION, session.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "format":"json",
                                  "content":"{\\"jobs\\":[{\\"title\\":\\"Data Engineer\\",\\"company\\":\\"Beta\\",\\"description\\":\\"Pipelines\\",\\"remote\\":true}]}"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.created").value(1));

        mockMvc.perform(get("/api/v1/jobs?q=Platform")
                        .header(HttpHeaders.AUTHORIZATION, session.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1));

        mockMvc.perform(post("/api/v1/jobs/sources")
                        .header(HttpHeaders.AUTHORIZATION, session.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name":"Example RSS",
                                  "type":"RSS_FEED",
                                  "configJson":"{\\"url\\":\\"https://example.com/jobs.rss\\"}"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("RSS_FEED"));

        mockMvc.perform(get("/api/v1/jobs/sources").header(HttpHeaders.AUTHORIZATION, session.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Example RSS"));
    }
}
