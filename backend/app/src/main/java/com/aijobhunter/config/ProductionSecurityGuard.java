package com.aijobhunter.config;

import com.aijobhunter.common.secrets.SecretsManager;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.stereotype.Component;

/**
 * Ensures secrets are supplied via environment (SecretsManager) and never left blank outside pure unit contexts.
 */
@Component
public class ProductionSecurityGuard {

    private static final Logger log = LoggerFactory.getLogger(ProductionSecurityGuard.class);

    private final Environment environment;
    private final SecretsManager secretsManager;

    public ProductionSecurityGuard(Environment environment, SecretsManager secretsManager) {
        this.environment = environment;
        this.secretsManager = secretsManager;
    }

    @PostConstruct
    void verify() {
        if (environment.acceptsProfiles(Profiles.of("test"))) {
            // JWT_SECRET injected by AbstractIntegrationTest @DynamicPropertySource
            secretsManager.require("JWT_SECRET");
            if (secretsManager.require("JWT_SECRET").length() < 32) {
                throw new IllegalStateException("JWT_SECRET must be at least 32 characters in tests");
            }
            return;
        }

        String jwt = secretsManager.require("JWT_SECRET");
        if (jwt.length() < 32) {
            throw new IllegalStateException("JWT_SECRET must be at least 32 characters");
        }
        if (looksLikePlaceholder(jwt)) {
            throw new IllegalStateException(
                    "JWT_SECRET looks like a placeholder. Generate a real secret (e.g. openssl rand -base64 48).");
        }

        String dbPassword = secretsManager.require("DATABASE_PASSWORD");
        if (looksLikePlaceholder(dbPassword)) {
            throw new IllegalStateException(
                    "DATABASE_PASSWORD looks like a placeholder. Set a real password via environment.");
        }

        if (environment.acceptsProfiles(Profiles.of("prod", "production"))) {
            log.info("Production secret presence checks passed");
        }
    }

    private static boolean looksLikePlaceholder(String value) {
        String v = value.toLowerCase();
        return v.contains("change-me")
                || v.contains("changeme")
                || v.contains("local-dev")
                || v.contains("sample")
                || v.contains("replace")
                || v.equals("password")
                || v.equals("secret");
    }
}
