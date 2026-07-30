package com.aijobhunter.documentplatform.infrastructure;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.aijobhunter.common.error.GlobalExceptionHandler;
import com.aijobhunter.common.error.ProblemDetailWriter;
import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.documentplatform.config.DocumentPlatformConfiguration;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

@SpringBootTest(classes = DocumentPlatformH2IntegrationTest.TestApp.class)
@AutoConfigureMockMvc
class DocumentPlatformH2IntegrationTest {

    @TempDir
    static java.nio.file.Path tempDir;

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry registry) {
        registry.add(
                "spring.datasource.url",
                () -> "jdbc:h2:mem:dp;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH");
        registry.add("spring.datasource.username", () -> "sa");
        registry.add("spring.datasource.password", () -> "");
        registry.add("spring.datasource.driver-class-name", () -> "org.h2.Driver");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        registry.add("spring.flyway.enabled", () -> "false");
        registry.add("app.documents.storage.provider", () -> "local");
        registry.add("app.documents.storage.local-root", () -> tempDir.toString());
    }

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @EntityScan(basePackages = "com.aijobhunter.documentplatform.domain.model")
    @EnableJpaRepositories(basePackages = "com.aijobhunter.documentplatform.infrastructure.persistence")
    @EnableMethodSecurity
    @Import({DocumentPlatformConfiguration.class, GlobalExceptionHandler.class, ProblemDetailWriter.class})
    static class TestApp {
        @Bean
        SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
            http.csrf(AbstractHttpConfigurer::disable)
                    .authorizeHttpRequests(auth -> auth.anyRequest().authenticated());
            return http.build();
        }

        @Bean
        ObjectMapper objectMapper() {
            return new ObjectMapper().findAndRegisterModules();
        }
    }

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    RequestPostProcessor auth;

    @BeforeEach
    void setUp() {
        UserPrincipal principal = new UserPrincipal(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "doc@example.com",
                "n/a",
                true,
                Set.of("CANDIDATE", "MEMBER"));
        auth = authentication(new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
    }

    @Test
    void uploadGetMetadataDownloadDelete() throws Exception {
        byte[] content = "Platform document content".getBytes(StandardCharsets.UTF_8);
        MockMultipartFile file =
                new MockMultipartFile("file", "hello.txt", "text/plain", content);

        MvcResult created = mockMvc.perform(multipart("/api/v1/documents").file(file).with(auth))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.originalFileName").value("hello.txt"))
                .andExpect(jsonPath("$.contentType").value("text/plain"))
                .andExpect(jsonPath("$.lifecycleState").value("AVAILABLE"))
                .andExpect(jsonPath("$.checksumSha256").isNotEmpty())
                .andReturn();

        JsonNode node = objectMapper.readTree(created.getResponse().getContentAsString());
        String id = node.get("id").asText();

        mockMvc.perform(get("/api/v1/documents/" + id).with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sizeBytes").value(content.length));

        mockMvc.perform(get("/api/v1/documents/" + id + "/metadata").with(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.extension").value("txt"));

        mockMvc.perform(get("/api/v1/documents/" + id + "/download").with(auth))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", org.hamcrest.Matchers.containsString("hello.txt")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .bytes(content));

        mockMvc.perform(delete("/api/v1/documents/" + id).with(auth)).andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/documents/" + id).with(auth)).andExpect(status().isNotFound());
    }

    @Test
    void rejectsUnsupportedType() throws Exception {
        MockMultipartFile file =
                new MockMultipartFile("file", "x.exe", "application/octet-stream", new byte[] {0x4d, 0x5a});
        mockMvc.perform(multipart("/api/v1/documents").file(file).with(auth)).andExpect(status().isBadRequest());
    }

    @Test
    void storageRootCreated() {
        org.junit.jupiter.api.Assertions.assertTrue(Files.isDirectory(tempDir));
    }
}
