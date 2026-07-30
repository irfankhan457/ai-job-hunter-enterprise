package com.aijobhunter.jobintelligence.application.pipeline;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aijobhunter.jobintelligence.domain.model.JobFamily;
import com.aijobhunter.jobintelligence.domain.model.JobSeniority;
import org.junit.jupiter.api.Test;

class JobNormalizationEngineTest {

    private final JobNormalizationEngine engine = new JobNormalizationEngine();

    @Test
    void extractsSkillsSalaryRemoteVisaSeniority() {
        String description =
                """
                We are hiring a Senior Backend Engineer for a remote team.
                Requires 5+ years of experience with Java, Spring Boot, PostgreSQL, Docker, and Kubernetes.
                Salary: $140,000 - $180,000 USD.
                Visa sponsorship available for exceptional candidates.
                """;
        var job = engine.normalize("Senior Backend Engineer (Remote)", "Acme Corp", "Remote - US", description);

        assertTrue(job.getSkills().contains("java"));
        assertTrue(job.getSkills().contains("spring"));
        assertTrue(job.getSkills().contains("postgresql"));
        assertTrue(job.isRemoteAllowed());
        assertTrue(job.isVisaSponsorship());
        assertEquals(JobSeniority.SENIOR, job.getSeniority());
        assertEquals(JobFamily.BACKEND, job.getJobFamily());
        assertEquals(140000, job.getSalaryMin());
        assertEquals(180000, job.getSalaryMax());
        assertEquals(5, job.getExperienceYearsMin());
        assertFalse(job.getContentHash().isBlank());
        assertFalse(job.getAudit().isEmpty());
    }
}
