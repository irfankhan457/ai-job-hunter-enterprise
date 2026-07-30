package com.aijobhunter.profileintelligence.db;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.testcontainers.DockerClientFactory;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Validates profile-intelligence Flyway V2 against real PostgreSQL when Docker is available.
 */
@Testcontainers(disabledWithoutDocker = true)
class ProfileIntelligenceFlywayTest {

    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("pi_flyway")
            .withUsername("pi")
            .withPassword("pi-test");

    @Test
    void migratesPiSchema() throws Exception {
        assumeTrue(DockerClientFactory.instance().isDockerAvailable(), "Docker not available");

        Flyway flyway = Flyway.configure()
                .dataSource(POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword())
                .locations("classpath:db/migration")
                .load();
        var result = flyway.migrate();
        assertTrue(result.migrationsExecuted >= 1, "expected V2 profile intelligence migration");

        try (Connection c = DriverManager.getConnection(
                        POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword());
                ResultSet rs = c.getMetaData().getTables(null, "public", "pi_profiles", null)) {
            assertTrue(rs.next(), "pi_profiles should exist");
        }

        try (Connection c = DriverManager.getConnection(
                        POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword());
                ResultSet rs = c.getMetaData().getTables(null, "public", "pi_profile_versions", null)) {
            assertTrue(rs.next(), "pi_profile_versions should exist");
        }
    }
}
