package com.aijobhunter.resumeparser.application.pipeline;

import com.aijobhunter.resumeparser.domain.model.CandidateResumeModel;
import com.aijobhunter.resumeparser.domain.model.CandidateResumeModel.EducationItem;
import com.aijobhunter.resumeparser.domain.model.CandidateResumeModel.ExperienceItem;
import com.aijobhunter.resumeparser.domain.model.CandidateResumeModel.ProjectItem;
import com.aijobhunter.resumeparser.domain.model.ResumeSection;
import com.aijobhunter.resumeparser.domain.model.ResumeSectionType;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/**
 * Deterministic entity extraction via regex and section heuristics. No AI/LLM.
 */
@Component
public class EntityExtractor {

    private static final Pattern EMAIL = Pattern.compile(
            "[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}", Pattern.CASE_INSENSITIVE);
    private static final Pattern PHONE = Pattern.compile(
            "(?:\\+?\\d{1,3}[\\s.-]?)?(?:\\(?\\d{2,4}\\)?[\\s.-]?)?\\d{3,4}[\\s.-]?\\d{3,4}");
    private static final Pattern LINKEDIN =
            Pattern.compile("https?://(?:www\\.)?linkedin\\.com/in/[\\w%-]+/?", Pattern.CASE_INSENSITIVE);
    private static final Pattern GITHUB =
            Pattern.compile("https?://(?:www\\.)?github\\.com/[\\w-]+/?", Pattern.CASE_INSENSITIVE);
    private static final Pattern URL = Pattern.compile("https?://[\\w./#?&=%-]+", Pattern.CASE_INSENSITIVE);
    private static final Pattern DATE_RANGE = Pattern.compile(
            "(?i)((?:Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec)[a-z]*\\s+\\d{4}|\\d{1,2}/\\d{4}|\\d{4})\\s*[-–—to]+\\s*((?:Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec)[a-z]*\\s+\\d{4}|\\d{1,2}/\\d{4}|\\d{4}|Present|Current)");

    private static final Set<String> SOFT_SKILL_HINTS = Set.of(
            "communication",
            "leadership",
            "teamwork",
            "problem solving",
            "collaboration",
            "adaptability",
            "time management",
            "creativity",
            "critical thinking",
            "mentoring");

    public CandidateResumeModel extract(String fullText, List<ResumeSection> sections) {
        CandidateResumeModel model = new CandidateResumeModel();
        String header = sections.stream()
                .filter(s -> s.type() == ResumeSectionType.HEADER)
                .map(ResumeSection::body)
                .findFirst()
                .orElse(fullText.length() > 800 ? fullText.substring(0, 800) : fullText);

        extractContacts(header, fullText, model);
        extractName(header, model);

        for (ResumeSection section : sections) {
            switch (section.type()) {
                case SUMMARY -> model.setSummary(trimTo(section.body(), 4000));
                case SKILLS -> addSkills(model.getSkills(), section.body());
                case TECHNICAL_SKILLS -> {
                    addSkills(model.getTechnicalSkills(), section.body());
                    addSkills(model.getSkills(), section.body());
                }
                case SOFT_SKILLS -> {
                    addSkills(model.getSoftSkills(), section.body());
                    addSkills(model.getSkills(), section.body());
                }
                case EXPERIENCE -> model.getExperience().addAll(parseExperience(section.body()));
                case EDUCATION -> model.getEducation().addAll(parseEducation(section.body()));
                case CERTIFICATIONS -> model.getCertifications().addAll(bulletLines(section.body()));
                case LANGUAGES -> model.getLanguages().addAll(bulletLines(section.body()));
                case PROJECTS -> model.getProjects().addAll(parseProjects(section.body()));
                case AWARDS -> model.getAwards().addAll(bulletLines(section.body()));
                case PUBLICATIONS -> model.getPublications().addAll(bulletLines(section.body()));
                case PATENTS -> model.getPatents().addAll(bulletLines(section.body()));
                case ACHIEVEMENTS -> model.getAchievements().addAll(bulletLines(section.body()));
                default -> {
                    // ignore
                }
            }
        }

        // classify soft vs technical among skills if soft section empty
        if (model.getSoftSkills().isEmpty()) {
            for (String skill : new ArrayList<>(model.getSkills())) {
                if (SOFT_SKILL_HINTS.contains(skill.toLowerCase(Locale.ROOT))) {
                    model.getSoftSkills().add(skill);
                } else {
                    model.getTechnicalSkills().add(skill);
                }
            }
        }
        return model;
    }

    private void extractContacts(String header, String fullText, CandidateResumeModel model) {
        Matcher em = EMAIL.matcher(fullText);
        if (em.find()) {
            model.setEmail(em.group());
        }
        Matcher ph = PHONE.matcher(fullText);
        while (ph.find()) {
            String candidate = ph.group().trim();
            String digits = candidate.replaceAll("\\D", "");
            // Accept NANP (10) and common international lengths (7–15) when separators present
            if (digits.length() >= 7 && digits.length() <= 15) {
                model.setPhone(candidate);
                break;
            }
        }
        Matcher li = LINKEDIN.matcher(fullText);
        if (li.find()) {
            model.setLinkedIn(li.group());
        }
        Matcher gh = GITHUB.matcher(fullText);
        if (gh.find()) {
            model.setGithub(gh.group());
        }
        Matcher url = URL.matcher(header);
        while (url.find()) {
            String u = url.group();
            if (u.toLowerCase(Locale.ROOT).contains("linkedin")
                    || u.toLowerCase(Locale.ROOT).contains("github")) {
                continue;
            }
            model.setPortfolio(u);
            break;
        }
        // location heuristic: line with city/state-like pattern in header
        for (String line : header.split("\n")) {
            String t = line.trim();
            if (t.matches("(?i).*(,?\\s*[A-Z]{2}\\s*\\d{5})|.*(Remote)|,\\s*[A-Za-z]+\\s*$")
                    && t.length() < 80
                    && !t.contains("@")) {
                model.setLocation(t);
                break;
            }
        }
    }

    private void extractName(String header, CandidateResumeModel model) {
        for (String line : header.split("\n")) {
            String t = line.trim();
            if (t.isEmpty() || t.contains("@") || t.startsWith("http")) {
                continue;
            }
            if (EMAIL.matcher(t).find() || PHONE.matcher(t).find()) {
                continue;
            }
            if (t.split("\\s+").length >= 2 && t.split("\\s+").length <= 5 && t.length() < 60) {
                // avoid section-like words
                String lower = t.toLowerCase(Locale.ROOT);
                if (lower.contains("resume") || lower.contains("curriculum")) {
                    continue;
                }
                model.setFullName(t);
                return;
            }
        }
    }

    private static void addSkills(Set<String> target, String body) {
        if (body == null || body.isBlank()) {
            return;
        }
        String flat = body.replace('\n', ',');
        for (String part : flat.split("[,;|/•·]+")) {
            String s = part.trim();
            if (s.length() >= 2 && s.length() <= 60 && !s.contains("  ")) {
                target.add(s);
            }
        }
    }

    private List<ExperienceItem> parseExperience(String body) {
        List<ExperienceItem> items = new ArrayList<>();
        if (body == null || body.isBlank()) {
            return items;
        }
        String[] blocks = body.split("\\n\\s*\\n");
        for (String block : blocks) {
            String[] lines = Arrays.stream(block.split("\n"))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .toArray(String[]::new);
            if (lines.length == 0) {
                continue;
            }
            String designation = lines[0];
            String company = lines.length > 1 ? lines[1] : null;
            String start = null;
            String end = null;
            Matcher dm = DATE_RANGE.matcher(block);
            if (dm.find()) {
                start = dm.group(1);
                end = dm.group(2);
            }
            // if first line has " | " or " at "
            if (designation.toLowerCase(Locale.ROOT).contains(" at ")) {
                String[] parts = designation.split("(?i)\\s+at\\s+", 2);
                designation = parts[0].trim();
                company = parts[1].trim();
            }
            String description = Arrays.stream(lines).skip(2).collect(Collectors.joining("\n"));
            items.add(new ExperienceItem(company, designation, start, end, trimTo(description, 2000)));
        }
        return items;
    }

    private List<EducationItem> parseEducation(String body) {
        List<EducationItem> items = new ArrayList<>();
        if (body == null || body.isBlank()) {
            return items;
        }
        for (String block : body.split("\\n\\s*\\n")) {
            String[] lines = Arrays.stream(block.split("\n"))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .toArray(String[]::new);
            if (lines.length == 0) {
                continue;
            }
            String institution = lines[0];
            String degree = lines.length > 1 ? lines[1] : null;
            String field = null;
            String dates = null;
            Matcher dm = DATE_RANGE.matcher(block);
            if (dm.find()) {
                dates = dm.group(1) + " - " + dm.group(2);
            }
            if (degree != null && degree.contains(" in ")) {
                String[] p = degree.split("(?i)\\s+in\\s+", 2);
                degree = p[0].trim();
                field = p[1].trim();
            }
            items.add(new EducationItem(institution, degree, field, dates));
        }
        return items;
    }

    private List<ProjectItem> parseProjects(String body) {
        List<ProjectItem> items = new ArrayList<>();
        if (body == null || body.isBlank()) {
            return items;
        }
        for (String block : body.split("\\n\\s*\\n")) {
            String[] lines = Arrays.stream(block.split("\n"))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .toArray(String[]::new);
            if (lines.length == 0) {
                continue;
            }
            String name = lines[0].replaceFirst("^[•\\-*]\\s*", "");
            String description = Arrays.stream(lines).skip(1).collect(Collectors.joining(" "));
            String tech = null;
            if (description.toLowerCase(Locale.ROOT).contains("tech")) {
                tech = description;
            }
            items.add(new ProjectItem(name, trimTo(description, 1500), tech));
        }
        return items;
    }

    private static List<String> bulletLines(String body) {
        if (body == null || body.isBlank()) {
            return List.of();
        }
        List<String> out = new ArrayList<>();
        for (String line : body.split("\n")) {
            String t = line.trim().replaceFirst("^[•\\-*]\\s*", "");
            if (t.length() >= 2) {
                out.add(t);
            }
        }
        return out;
    }

    private static String trimTo(String s, int max) {
        if (s == null) {
            return null;
        }
        String t = s.trim();
        return t.length() <= max ? t : t.substring(0, max);
    }
}
