package com.aijobhunter.resumeparser.application.pipeline;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class EntityExtractorTest {

    @Test
    void extractsContactsSkillsExperience() {
        String text =
                """
                Ada Lovelace
                ada@analytical.engine | +1-555-010-9988
                https://linkedin.com/in/ada | https://github.com/ada
                London, UK

                SUMMARY
                Mathematician and computing pioneer.

                TECHNICAL SKILLS
                Mathematics, Algorithms, Logic

                SOFT SKILLS
                Communication, Leadership

                EXPERIENCE
                Analyst at Babbage Lab
                Jan 1842 - Present
                Worked on the Analytical Engine.

                EDUCATION
                Cambridge
                Mathematics

                CERTIFICATIONS
                Fellow of the Royal Society

                LANGUAGES
                English, French

                PROJECTS
                Analytical Engine Notes
                Documentation and algorithms

                AWARDS
                First computer programmer (honorary)

                PUBLICATIONS
                Notes on the Analytical Engine

                PATENTS
                None listed

                ACHIEVEMENTS
                Invented the concept of a computer algorithm
                """;

        TextNormalizer normalizer = new TextNormalizer();
        SectionDetector detector = new SectionDetector();
        EntityExtractor extractor = new EntityExtractor();
        String norm = normalizer.normalize(text);
        var model = extractor.extract(norm, detector.detect(norm));

        assertEquals("Ada Lovelace", model.getFullName());
        assertEquals("ada@analytical.engine", model.getEmail());
        assertNotNull(model.getPhone());
        assertNotNull(model.getLinkedIn());
        assertNotNull(model.getGithub());
        assertTrue(model.getTechnicalSkills().contains("Mathematics") || model.getSkills().contains("Mathematics"));
        assertTrue(model.getSoftSkills().stream().anyMatch(s -> s.toLowerCase().contains("communication")));
        assertTrue(model.getExperience().size() >= 1);
        assertTrue(model.getEducation().size() >= 1);
        assertTrue(model.getCertifications().size() >= 1);
        assertTrue(model.getLanguages().size() >= 1);
        assertTrue(model.getProjects().size() >= 1);
        assertTrue(model.getAwards().size() >= 1);
        assertTrue(model.getPublications().size() >= 1);
        assertTrue(model.getAchievements().size() >= 1);
    }
}
