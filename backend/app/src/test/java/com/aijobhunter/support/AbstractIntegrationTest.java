package com.aijobhunter.support;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import({TestDataConfig.class, TestAuthHelper.class})
public abstract class AbstractIntegrationTest {

    /**
     * Secrets are never hard-coded in main config; tests inject ephemeral values.
     */
    @DynamicPropertySource
    static void injectTestSecrets(DynamicPropertyRegistry registry) {
        registry.add("JWT_SECRET", () -> "test-ephemeral-jwt-secret-min-32-chars-ok");
        registry.add("app.security.jwt.secret", () -> "test-ephemeral-jwt-secret-min-32-chars-ok");
        registry.add("DATABASE_URL", () -> "jdbc:h2:mem:aijh;MODE=PostgreSQL;DB_CLOSE_DELAY=-1");
        registry.add("DATABASE_USER", () -> "sa");
        registry.add("DATABASE_PASSWORD", () -> "test-db-password-not-for-prod");
        registry.add("APP_CORS_ORIGINS", () -> "http://localhost:4200");
    }

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected TestAuthHelper authHelper;
}
