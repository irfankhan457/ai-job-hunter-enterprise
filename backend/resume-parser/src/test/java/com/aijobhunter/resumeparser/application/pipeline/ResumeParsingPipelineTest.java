package com.aijobhunter.resumeparser.application.pipeline;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aijobhunter.resumeparser.domain.model.ParseStatus;
import com.aijobhunter.resumeparser.infrastructure.extract.PlainTextExtractor;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ResumeParsingPipelineTest {

    private final ResumeParsingPipeline pipeline = new ResumeParsingPipeline(
            List.of(new PlainTextExtractor()),
            new TextNormalizer(),
            new SectionDetector(),
            new EntityExtractor(),
            new ConfidenceScorer());

    @Test
    void parsesTxtResumeDeterministically() {
        String resume =
                """
                Grace Hopper
                grace@navy.mil
                Arlington, VA

                SUMMARY
                Rear Admiral and computer scientist.

                SKILLS
                COBOL, Compilers, Mentoring

                EXPERIENCE
                Technical Fellow at UNIVAC
                1952 - 1966
                Developed early compilers.

                EDUCATION
                Yale University
                PhD in Mathematics
                """;
        byte[] bytes = resume.getBytes(StandardCharsets.UTF_8);
        var result = pipeline.parse(UUID.randomUUID(), "text/plain", "txt", bytes);
        assertEquals(ParseStatus.SUCCEEDED, result.status());
        assertTrue(result.confidenceScore() > 0.4);
        assertEquals("Grace Hopper", result.resume().getFullName());
        assertEquals("grace@navy.mil", result.resume().getEmail());
        assertTrue(result.parsingMetadata().containsKey("durationMs"));
    }

    @Test
    void meetsPerformanceTargetForLongResume() {
        StringBuilder sb = new StringBuilder();
        sb.append("Alex Engineer\nalex@example.com\n+1-555-123-4567\nSan Francisco, CA\n\n");
        sb.append("SUMMARY\nSenior backend engineer with distributed systems experience.\n\n");
        sb.append("SKILLS\nJava, Spring Boot, PostgreSQL, Kafka, Redis, Kubernetes\n\n");
        sb.append("EXPERIENCE\n");
        for (int i = 0; i < 40; i++) {
            sb.append("Senior Engineer at Company")
                    .append(i)
                    .append("\n")
                    .append("Jan 201")
                    .append(i % 10)
                    .append(" - Present\n")
                    .append("Built scalable services and mentored engineers. ".repeat(8))
                    .append("\n\n");
        }
        sb.append("EDUCATION\nState University\nB.S. Computer Science\n\n");
        // ~5 pages of text density
        byte[] bytes = sb.toString().getBytes(StandardCharsets.UTF_8);
        long start = System.nanoTime();
        var result = pipeline.parse(UUID.randomUUID(), "text/plain", "txt", bytes);
        long ms = (System.nanoTime() - start) / 1_000_000L;
        assertTrue(result.resume().getExperience().size() >= 1);
        assertTrue(ms < 500, "expected parse under 500ms, was " + ms + "ms");
    }
}
