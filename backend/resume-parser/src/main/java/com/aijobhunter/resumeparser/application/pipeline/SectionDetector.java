package com.aijobhunter.resumeparser.application.pipeline;

import com.aijobhunter.resumeparser.domain.model.ResumeSection;
import com.aijobhunter.resumeparser.domain.model.ResumeSectionType;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

@Component
public class SectionDetector {

    private static final List<HeadingRule> RULES = List.of(
            new HeadingRule(ResumeSectionType.SUMMARY, "^(summary|profile|objective|about me|professional summary)\\b"),
            new HeadingRule(
                    ResumeSectionType.TECHNICAL_SKILLS,
                    "^(technical skills|tech skills|technologies|technical expertise)\\b"),
            new HeadingRule(ResumeSectionType.SOFT_SKILLS, "^(soft skills|interpersonal skills)\\b"),
            new HeadingRule(ResumeSectionType.SKILLS, "^(skills|core competencies|key skills|expertise)\\b"),
            new HeadingRule(
                    ResumeSectionType.EXPERIENCE,
                    "^(experience|work experience|professional experience|employment|work history)\\b"),
            new HeadingRule(ResumeSectionType.EDUCATION, "^(education|academic|academics)\\b"),
            new HeadingRule(ResumeSectionType.CERTIFICATIONS, "^(certifications?|licenses?|credentials)\\b"),
            new HeadingRule(ResumeSectionType.LANGUAGES, "^(languages?)\\b"),
            new HeadingRule(ResumeSectionType.PROJECTS, "^(projects?|personal projects|side projects)\\b"),
            new HeadingRule(ResumeSectionType.AWARDS, "^(awards?|honors?|honours?)\\b"),
            new HeadingRule(ResumeSectionType.PUBLICATIONS, "^(publications?|papers?)\\b"),
            new HeadingRule(ResumeSectionType.PATENTS, "^(patents?)\\b"),
            new HeadingRule(
                    ResumeSectionType.ACHIEVEMENTS, "^(achievements?|accomplishments?|key achievements)\\b"));

    public List<ResumeSection> detect(String normalizedText) {
        if (normalizedText == null || normalizedText.isBlank()) {
            return List.of();
        }
        String[] lines = normalizedText.split("\n");
        List<Integer> headingIdx = new ArrayList<>();
        List<ResumeSectionType> types = new ArrayList<>();
        List<String> titles = new ArrayList<>();

        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.isEmpty()) {
                continue;
            }
            ResumeSectionType type = matchHeading(line);
            if (type != null) {
                headingIdx.add(i);
                types.add(type);
                titles.add(line);
            }
        }

        List<ResumeSection> sections = new ArrayList<>();
        if (headingIdx.isEmpty()) {
            sections.add(new ResumeSection(ResumeSectionType.HEADER, "Header", normalizedText));
            return sections;
        }

        // preamble as header
        if (headingIdx.getFirst() > 0) {
            String body = join(lines, 0, headingIdx.getFirst());
            if (!body.isBlank()) {
                sections.add(new ResumeSection(ResumeSectionType.HEADER, "Header", body));
            }
        }

        for (int h = 0; h < headingIdx.size(); h++) {
            int start = headingIdx.get(h) + 1;
            int end = h + 1 < headingIdx.size() ? headingIdx.get(h + 1) : lines.length;
            String body = join(lines, start, end);
            sections.add(new ResumeSection(types.get(h), titles.get(h), body));
        }
        return sections;
    }

    private static ResumeSectionType matchHeading(String line) {
        String cleaned = line.replaceAll("[:\\-–—|]+$", "").trim();
        if (cleaned.length() > 60) {
            return null;
        }
        String lower = cleaned.toLowerCase(Locale.ROOT);
        // headings are often ALL CAPS or Title Case short lines
        boolean looksLikeHeading = cleaned.equals(cleaned.toUpperCase(Locale.ROOT))
                || cleaned.matches("[A-Za-z][A-Za-z /&]+")
                || cleaned.endsWith(":");
        if (!looksLikeHeading && cleaned.length() > 40) {
            return null;
        }
        for (HeadingRule rule : RULES) {
            if (rule.pattern.matcher(lower).find()) {
                return rule.type;
            }
        }
        return null;
    }

    private static String join(String[] lines, int from, int to) {
        StringBuilder sb = new StringBuilder();
        for (int i = from; i < to && i < lines.length; i++) {
            sb.append(lines[i]).append('\n');
        }
        return sb.toString().trim();
    }

    private record HeadingRule(ResumeSectionType type, Pattern pattern) {
        HeadingRule(ResumeSectionType type, String regex) {
            this(type, Pattern.compile(regex, Pattern.CASE_INSENSITIVE));
        }
    }
}
