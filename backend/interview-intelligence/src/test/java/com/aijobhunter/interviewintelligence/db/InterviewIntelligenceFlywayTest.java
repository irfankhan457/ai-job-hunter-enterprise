package com.aijobhunter.interviewintelligence.db;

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

@Testcontainers(disabledWithoutDocker = true)
class InterviewIntelligenceFlywayTest {

    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("ii")
            .withUsername("ii")
            .withPassword("ii-test");

    @Test
    void migratesSchema() throws Exception {
        assumeTrue(DockerClientFactory.instance().isDockerAvailable(), "Docker not available");
        Flyway flyway = Flyway.configure()
                .dataSource(POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword())
                .locations("classpath:db/migration")
                .load();
        assertTrue(flyway.migrate().migrationsExecuted >= 1);
        try (Connection c = DriverManager.getConnection(
                        POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword());
                ResultSet rs = c.getMetaData().getTables(null, "public", "ii_prep_workspaces", null)) {
            assertTrue(rs.next());
        }
        try (Connection c = DriverManager.getConnection(
                        POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword());
                ResultSet rs = c.getMetaData().getTables(null, "public", "ii_mock_sessions", null)) {
            assertTrue(rs.next());
        }
        try (Connection c = DriverManager.getConnection(
                        POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword());
                ResultSet rs = c.getMetaData().getTables(null, "public", "ii_question_enrichments", null)) {
            assertTrue(rs.next(), "V11 ii_question_enrichments should exist");
        }
        try (Connection c = DriverManager.getConnection(
                        POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword());
                ResultSet rs = c.getMetaData().getColumns(null, "public", "ii_model_answers", "common_mistakes_json")) {
            assertTrue(rs.next(), "V12 ii_model_answers.common_mistakes_json should exist");
        }
        try (Connection c = DriverManager.getConnection(
                        POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword());
                ResultSet rs = c.getMetaData().getColumns(null, "public", "ii_practice_answers", "strengths_json")) {
            assertTrue(rs.next(), "V13 ii_practice_answers.strengths_json should exist");
        }
        try (Connection c = DriverManager.getConnection(
                        POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword());
                ResultSet rs = c.getMetaData().getColumns(null, "public", "ii_mock_sessions", "summary_json")) {
            assertTrue(rs.next(), "V14 ii_mock_sessions.summary_json should exist");
        }
        try (Connection c = DriverManager.getConnection(
                        POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword());
                ResultSet rs = c.getMetaData().getTables(null, "public", "ii_readiness_snapshots", null)) {
            assertTrue(rs.next(), "V15 ii_readiness_snapshots should exist");
        }
        try (Connection c = DriverManager.getConnection(
                        POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword());
                ResultSet rs = c.createStatement()
                        .executeQuery(
                                "SELECT 1 FROM pg_indexes WHERE indexname = 'idx_ii_mock_sessions_status_updated'")) {
            assertTrue(rs.next(), "V16 idx_ii_mock_sessions_status_updated should exist");
        }
        try (Connection c = DriverManager.getConnection(
                        POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword());
                ResultSet rs = c.getMetaData().getTables(null, "public", "ii_scheduler_locks", null)) {
            assertTrue(rs.next(), "V17 ii_scheduler_locks should exist");
        }
    }
}
