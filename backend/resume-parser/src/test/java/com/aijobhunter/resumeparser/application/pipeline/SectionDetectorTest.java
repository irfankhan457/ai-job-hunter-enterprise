package com.aijobhunter.resumeparser.application.pipeline;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aijobhunter.resumeparser.domain.model.ResumeSectionType;
import org.junit.jupiter.api.Test;

class SectionDetectorTest {

    @Test
    void detectsCommonHeadings() {
        String text =
                """
                Jane Doe
                jane@example.com

                SUMMARY
                Experienced engineer.

                SKILLS
                Java, Spring, PostgreSQL

                EXPERIENCE
                Senior Engineer at Acme

                EDUCATION
                MIT
                """;
        var sections = new SectionDetector().detect(new TextNormalizer().normalize(text));
        assertTrue(sections.stream().anyMatch(s -> s.type() == ResumeSectionType.SUMMARY));
        assertTrue(sections.stream().anyMatch(s -> s.type() == ResumeSectionType.SKILLS));
        assertTrue(sections.stream().anyMatch(s -> s.type() == ResumeSectionType.EXPERIENCE));
        assertTrue(sections.stream().anyMatch(s -> s.type() == ResumeSectionType.EDUCATION));
    }
}
