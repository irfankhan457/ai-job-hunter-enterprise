package com.aijobhunter.jobs.ingestion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.time.Instant;
import org.junit.jupiter.api.Test;

class JobContentHasherTest {

    @Test
    void stableForSameContent() {
        NormalizedJob job = sample("Engineer", "Acme", "Remote");
        assertEquals(JobContentHasher.hash(job), JobContentHasher.hash(job));
    }

    @Test
    void changesWhenTitleChanges() {
        assertNotEquals(
                JobContentHasher.hash(sample("A", "Acme", "Remote")),
                JobContentHasher.hash(sample("B", "Acme", "Remote")));
    }

    private static NormalizedJob sample(String title, String company, String location) {
        return new NormalizedJob(
                "ext-1",
                title,
                company,
                location,
                true,
                "SENIOR",
                "FULL_TIME",
                100000,
                150000,
                "USD",
                "Build systems",
                "https://example.com",
                "Java",
                Instant.now(),
                null);
    }
}
