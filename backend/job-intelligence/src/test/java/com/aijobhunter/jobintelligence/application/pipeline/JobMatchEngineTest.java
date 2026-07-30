package com.aijobhunter.jobintelligence.application.pipeline;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aijobhunter.jobintelligence.application.port.ProfileSnapshot;
import com.aijobhunter.jobintelligence.domain.model.JobPosting;
import com.aijobhunter.jobintelligence.domain.model.NormalizedJob;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class JobMatchEngineTest {

    private final JobMatchEngine engine = new JobMatchEngine();

    @Test
    void scoresHigherWhenSkillsAlign() {
        ProfileSnapshot profile = profile(List.of("java", "spring", "postgresql", "docker"));
        JobPosting job = job();
        var result = engine.match(profile, job, Set.of("java", "spring", "postgresql", "kubernetes"));
        assertTrue(result.matchScore() > 0.4);
        assertTrue(result.missingSkills().contains("kubernetes"));
    }

    private static ProfileSnapshot profile(List<String> skills) {
        return new ProfileSnapshot(
                UUID.randomUUID(),
                "Alex",
                "Senior Backend Engineer",
                "Java APIs",
                "SENIOR",
                6,
                skills);
    }

    private static JobPosting job() {
        JobPosting job = new JobPosting(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID());
        NormalizedJob n = new NormalizedJob();
        n.setTitle("Backend Engineer");
        n.setCompany("Acme");
        n.setDescription("Java Spring PostgreSQL");
        n.setNormalizedTitle("backend engineer");
        n.setContentHash("h");
        n.setRemoteAllowed(true);
        job.applyNormalized(n, "[\"java\",\"spring\",\"postgresql\"]", "notes");
        return job;
    }
}
