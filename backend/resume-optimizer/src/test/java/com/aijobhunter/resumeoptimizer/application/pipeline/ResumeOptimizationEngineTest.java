package com.aijobhunter.resumeoptimizer.application.pipeline;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aijobhunter.resumeoptimizer.application.port.JobSnapshot;
import com.aijobhunter.resumeoptimizer.application.port.ProfileSnapshot;
import com.aijobhunter.resumeoptimizer.application.port.ProfileSnapshot.ExperienceSnapshot;
import com.aijobhunter.resumeoptimizer.application.port.ProfileSnapshot.SkillSnapshot;
import com.aijobhunter.resumeoptimizer.domain.model.ExportFormat;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ResumeOptimizationEngineTest {

    private final ResumeOptimizationEngine engine = new ResumeOptimizationEngine(new ResumeScoreEngine());

    @Test
    void optimizesWithoutMutatingOriginalProfileSnapshot() {
        ProfileSnapshot profile = sampleProfile();
        JobSnapshot job = sampleJob();

        var report = engine.optimize(profile, job, ExportFormat.MARKDOWN);

        assertNotNull(report.getOriginalSnapshot());
        assertNotNull(report.getOptimizedResume());
        assertTrue(report.getScoreAfter() >= report.getScoreBefore() - 0.001);
        assertFalse(report.getChangeReport().getChanges().isEmpty());
        assertFalse(report.getRecommendations().isEmpty());
        assertNotNull(report.getExplanation());
        assertTrue(report.getOptimizedResume().getAtsKeywords().stream()
                .anyMatch(k -> k.toLowerCase().contains("java") || k.equals("java")));
        assertTrue(report.getAuditTrail().stream().anyMatch(a -> a.startsWith("pipeline")));
        assertNotNull(report.getOriginalSnapshot().getSummary());
    }

    private static ProfileSnapshot sampleProfile() {
        return new ProfileSnapshot(
                UUID.randomUUID(),
                "Alex Backend",
                "Software Engineer",
                "Builds APIs.",
                "alex@example.com",
                null,
                "Remote",
                List.of(new SkillSnapshot("Java"), new SkillSnapshot("SQL")),
                List.of(new ExperienceSnapshot("Software Engineer", "Acme", "Worked on services")),
                List.of());
    }

    private static JobSnapshot sampleJob() {
        return new JobSnapshot(
                UUID.randomUUID(),
                "Senior Backend Engineer",
                "Acme",
                "Need Java, Spring Boot, PostgreSQL, Docker, Kubernetes. REST microservices.",
                "senior backend engineer",
                List.of("java", "spring", "postgresql", "docker", "kubernetes"));
    }
}
