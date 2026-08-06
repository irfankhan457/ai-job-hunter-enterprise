package com.aijobhunter.coverletterintelligence.application.pipeline;

import com.aijobhunter.coverletterintelligence.application.pipeline.CoverLetterReviewResult.AtsMetrics;
import com.aijobhunter.coverletterintelligence.application.pipeline.CoverLetterReviewResult.ReviewFinding;
import com.aijobhunter.coverletterintelligence.application.port.acl.CompanySnapshot;
import com.aijobhunter.coverletterintelligence.application.port.acl.JobSnapshot;
import com.aijobhunter.coverletterintelligence.application.port.acl.ProfileSnapshot;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

/**
 * Deterministic cover letter review / ATS evaluation engine.
 * AI may explain results only via {@link com.aijobhunter.coverletterintelligence.application.port.acl.CoverLetterAIPort};
 * never invents experience and never lets AI calculate scores.
 */
@Component
public class CoverLetterReviewEngine {

    private static final Pattern WORD = Pattern.compile("[A-Za-z0-9+#./-]{2,}");
    private static final Set<String> ACTION_VERBS = Set.of(
            "led", "built", "designed", "delivered", "improved", "optimized", "implemented", "developed",
            "managed", "created", "launched", "reduced", "increased", "drove", "owned", "architected",
            "collaborated", "mentored", "shipped", "resolved");
    private static final Set<String> STOP = Set.of(
            "the", "and", "for", "with", "that", "this", "from", "your", "you", "are", "our", "will", "have");

    public CoverLetterReviewResult review(
            String body,
            ProfileSnapshot profile,
            JobSnapshot job,
            CompanySnapshot company) {
        if (body == null || body.isBlank()) {
            throw new IllegalArgumentException("cover letter body is required");
        }

        AtsMetrics ats = evaluateAts(body, profile, job, company);
        List<ReviewFinding> findings = buildFindings(body, profile, job, company, ats);
        Map<String, Double> dimensions = buildDimensionScores(ats);
        String summary = buildSummary(ats, findings);

        return new CoverLetterReviewResult(
                ats,
                findings,
                dimensions,
                summary,
                Instant.now(),
                "DETERMINISTIC",
                null,
                "none",
                null,
                null,
                null,
                0,
                null);
    }

    public AtsMetrics evaluateAts(
            String body, ProfileSnapshot profile, JobSnapshot job, CompanySnapshot company) {
        String text = body == null ? "" : body;
        String lower = text.toLowerCase(Locale.ROOT);
        List<String> jobSkills = job == null || job.skills() == null ? List.of() : job.skills();

        List<String> missing = new ArrayList<>();
        int skillHits = 0;
        for (String skill : jobSkills) {
            if (skill == null || skill.isBlank()) {
                continue;
            }
            if (lower.contains(skill.toLowerCase(Locale.ROOT))) {
                skillHits++;
            } else {
                missing.add(skill.trim());
            }
        }
        double keywordDensity = jobSkills.isEmpty()
                ? 70.0
                : 100.0 * skillHits / jobSkills.size();

        double sectionCompleteness = sectionCompleteness(text);
        double formatting = formattingQuality(text);
        double readability = readability(text);
        double length = lengthScore(text);
        double actionVerbs = actionVerbScore(lower);
        double duplicates = duplicateWordingScore(text);
        double jobAlign = jobAlignment(lower, job, keywordDensity);
        double companyAlign = companyAlignment(lower, company, job);
        double grammar = grammarScore(text);
        double tone = toneScore(lower);

        double overall = keywordDensity * 0.18
                + sectionCompleteness * 0.12
                + formatting * 0.08
                + readability * 0.10
                + length * 0.08
                + actionVerbs * 0.08
                + duplicates * 0.06
                + jobAlign * 0.12
                + companyAlign * 0.08
                + grammar * 0.05
                + tone * 0.05;

        return new AtsMetrics(
                round(overall),
                round(keywordDensity),
                round(sectionCompleteness),
                round(formatting),
                round(readability),
                round(length),
                round(actionVerbs),
                round(duplicates),
                round(jobAlign),
                round(companyAlign),
                round(grammar),
                round(tone),
                List.copyOf(missing));
    }

    private List<ReviewFinding> buildFindings(
            String body,
            ProfileSnapshot profile,
            JobSnapshot job,
            CompanySnapshot company,
            AtsMetrics ats) {
        List<ReviewFinding> out = new ArrayList<>();
        String lower = body.toLowerCase(Locale.ROOT);

        if (ats.keywordDensity() < 60) {
            out.add(new ReviewFinding(
                    "KEYWORD_COVERAGE",
                    "KEYWORD",
                    "Keyword coverage is low relative to job skills; surface profile-aligned terms already earned",
                    "HIGH"));
        }
        for (String missing : ats.missingKeywords().stream().limit(5).toList()) {
            out.add(new ReviewFinding(
                    "MISSING_KEYWORD",
                    "KEYWORD",
                    "Missing job keyword in letter: " + missing + " (only include if present on profile)",
                    "MEDIUM"));
        }
        if (ats.sectionCompleteness() < 70) {
            out.add(new ReviewFinding(
                    "SECTION_COMPLETENESS",
                    "FORMATTING",
                    "Letter structure is incomplete — ensure greeting, body paragraphs, and closing",
                    "HIGH"));
        }
        if (ats.formattingQuality() < 70) {
            out.add(new ReviewFinding(
                    "FORMATTING",
                    "FORMATTING",
                    "Formatting quality can be improved for ATS (plain text, limited special characters)",
                    "MEDIUM"));
        }
        if (ats.readability() < 65) {
            out.add(new ReviewFinding(
                    "READABILITY",
                    "GRAMMAR",
                    "Readability score is modest — aim for clear 12–22 word sentences",
                    "MEDIUM"));
        }
        if (ats.lengthScore() < 60) {
            out.add(new ReviewFinding(
                    "LENGTH",
                    "FORMATTING",
                    "Length is outside the preferred 250–400 word professional range",
                    "MEDIUM"));
        }
        if (ats.actionVerbsScore() < 50) {
            out.add(new ReviewFinding(
                    "ACTION_VERBS",
                    "PROFESSIONAL_TONE",
                    "Add stronger action verbs grounded in real experience (e.g., delivered, led, built)",
                    "LOW"));
        }
        if (ats.duplicateWordingScore() < 60) {
            out.add(new ReviewFinding(
                    "DUPLICATE_WORDING",
                    "CONSISTENCY",
                    "Repetitive phrasing detected — reduce duplicate wording across paragraphs",
                    "LOW"));
        }
        if (ats.jobAlignment() < 60) {
            out.add(new ReviewFinding(
                    "JOB_ALIGNMENT",
                    "JOB_ALIGNMENT",
                    "Job alignment is weak — reference the target role title and overlapping skills",
                    "HIGH"));
        }
        if (ats.companyAlignment() < 55) {
            out.add(new ReviewFinding(
                    "COMPANY_ALIGNMENT",
                    "COMPANY_ALIGNMENT",
                    "Company alignment is weak — mention the company name/industry when known",
                    "MEDIUM"));
        }
        if (ats.grammarScore() < 70) {
            out.add(new ReviewFinding(
                    "GRAMMAR",
                    "GRAMMAR",
                    "Grammar confidence is moderate — check capitalization and sentence endings",
                    "MEDIUM"));
        }
        if (ats.toneScore() < 70) {
            out.add(new ReviewFinding(
                    "PROFESSIONAL_TONE",
                    "PROFESSIONAL_TONE",
                    "Professional tone can be strengthened with formal greeting and sign-off",
                    "MEDIUM"));
        }
        if (profile != null
                && profile.yearsExperience() != null
                && profile.yearsExperience() >= 5
                && !lower.contains("lead")
                && !lower.contains("ownership")
                && !lower.contains("mentor")) {
            out.add(new ReviewFinding(
                    "CONSISTENCY_EXPERIENCE",
                    "CONSISTENCY",
                    "Experience level suggests leadership themes could be highlighted if already true on profile",
                    "LOW"));
        }
        if (out.isEmpty()) {
            out.add(new ReviewFinding(
                    "READY",
                    "OVERALL",
                    "Review metrics look solid — ready for manual approval or light polish",
                    "LOW"));
        }
        return List.copyOf(out);
    }

    private Map<String, Double> buildDimensionScores(AtsMetrics ats) {
        Map<String, Double> map = new LinkedHashMap<>();
        map.put("ats", ats.overallAtsScore());
        map.put("keyword", ats.keywordDensity());
        map.put("formatting", ats.formattingQuality());
        map.put("grammar", ats.grammarScore());
        map.put("professionalTone", ats.toneScore());
        map.put("consistency", ats.duplicateWordingScore());
        map.put("companyAlignment", ats.companyAlignment());
        map.put("jobAlignment", ats.jobAlignment());
        map.put("readability", ats.readability());
        map.put("sectionCompleteness", ats.sectionCompleteness());
        return Map.copyOf(map);
    }

    private String buildSummary(AtsMetrics ats, List<ReviewFinding> findings) {
        long high = findings.stream().filter(f -> "HIGH".equals(f.severity())).count();
        return "Overall ATS score "
                + ats.overallAtsScore()
                + "/100 with "
                + findings.size()
                + " findings ("
                + high
                + " high priority).";
    }

    private double sectionCompleteness(String text) {
        String lower = text.toLowerCase(Locale.ROOT);
        double score = 0;
        if (lower.contains("dear ")) {
            score += 25;
        }
        if (text.split("\\R\\s*\\R+").length >= 3) {
            score += 35;
        } else if (text.split("\\R\\s*\\R+").length >= 2) {
            score += 20;
        }
        if (lower.contains("sincerely") || lower.contains("regards") || lower.contains("respectfully")) {
            score += 25;
        }
        if (wordCount(text) >= 80) {
            score += 15;
        }
        return Math.min(100, score);
    }

    private double formattingQuality(String text) {
        double score = 70;
        if (!text.contains("<") && !text.contains("{") && !text.contains("[")) {
            score += 15;
        }
        long special = text.chars().filter(c -> !Character.isLetterOrDigit(c) && !Character.isWhitespace(c)).count();
        if (text.length() > 0 && special < text.length() * 0.08) {
            score += 10;
        }
        if (text.contains("\t")) {
            score -= 10;
        }
        return Math.max(0, Math.min(100, score));
    }

    private double readability(String text) {
        List<String> sentences = Arrays.stream(text.split("[.!?]+"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
        if (sentences.isEmpty()) {
            return 40;
        }
        double avg = sentences.stream().mapToInt(s -> s.split("\\s+").length).average().orElse(20);
        if (avg >= 12 && avg <= 22) {
            return 90;
        }
        if (avg >= 8 && avg <= 28) {
            return 75;
        }
        if (avg >= 5 && avg <= 35) {
            return 60;
        }
        return 45;
    }

    private double lengthScore(String text) {
        int words = wordCount(text);
        if (words >= 250 && words <= 400) {
            return 95;
        }
        if (words >= 180 && words <= 500) {
            return 80;
        }
        if (words >= 120 && words <= 600) {
            return 65;
        }
        if (words >= 80 && words <= 700) {
            return 50;
        }
        return 35;
    }

    private double actionVerbScore(String lower) {
        long hits = ACTION_VERBS.stream().filter(lower::contains).count();
        if (hits >= 4) {
            return 90;
        }
        if (hits >= 2) {
            return 75;
        }
        if (hits == 1) {
            return 55;
        }
        return 35;
    }

    private double duplicateWordingScore(String text) {
        String[] words = text.toLowerCase(Locale.ROOT).split("\\s+");
        if (words.length < 10) {
            return 70;
        }
        Set<String> seenPhrases = new LinkedHashSet<>();
        int dups = 0;
        for (int i = 0; i <= words.length - 4; i++) {
            String phrase = words[i] + " " + words[i + 1] + " " + words[i + 2] + " " + words[i + 3];
            if (!STOP.contains(words[i]) && !seenPhrases.add(phrase)) {
                dups++;
            }
        }
        if (dups == 0) {
            return 95;
        }
        if (dups <= 2) {
            return 75;
        }
        if (dups <= 5) {
            return 55;
        }
        return 35;
    }

    private double jobAlignment(String lower, JobSnapshot job, double keywordDensity) {
        double score = keywordDensity * 0.7;
        if (job != null && job.title() != null && !job.title().isBlank()
                && lower.contains(job.title().toLowerCase(Locale.ROOT))) {
            score += 20;
        }
        if (job != null && job.company() != null && !job.company().isBlank()
                && lower.contains(job.company().toLowerCase(Locale.ROOT))) {
            score += 10;
        }
        return Math.min(100, score);
    }

    private double companyAlignment(String lower, CompanySnapshot company, JobSnapshot job) {
        double score = 40;
        if (company != null) {
            if (company.name() != null && !company.name().isBlank()
                    && lower.contains(company.name().toLowerCase(Locale.ROOT))) {
                score += 35;
            }
            if (company.industry() != null && !company.industry().isBlank()
                    && lower.contains(company.industry().toLowerCase(Locale.ROOT))) {
                score += 15;
            }
        } else if (job != null && job.company() != null && !job.company().isBlank()
                && lower.contains(job.company().toLowerCase(Locale.ROOT))) {
            score += 30;
        } else {
            score = 55;
        }
        return Math.min(100, score);
    }

    private double grammarScore(String text) {
        double score = 70;
        String[] lines = text.split("\\R");
        int capsOk = 0;
        int total = 0;
        for (String line : lines) {
            String t = line.trim();
            if (t.isEmpty()) {
                continue;
            }
            total++;
            if (Character.isUpperCase(t.charAt(0))) {
                capsOk++;
            }
        }
        if (total > 0) {
            score = 50 + 40.0 * capsOk / total;
        }
        if (!text.contains(".")) {
            score -= 10;
        }
        return Math.max(0, Math.min(100, score));
    }

    private double toneScore(String lower) {
        double score = 50;
        if (lower.startsWith("dear ")) {
            score += 15;
        }
        if (lower.contains("sincerely") || lower.contains("regards")) {
            score += 15;
        }
        if (lower.contains("i am writing") || lower.contains("express my interest")) {
            score += 10;
        }
        for (String slang : List.of("gonna", "wanna", "lol", "omg")) {
            if (lower.contains(slang)) {
                score -= 15;
            }
        }
        return Math.max(0, Math.min(100, score));
    }

    private static int wordCount(String text) {
        if (text == null || text.isBlank()) {
            return 0;
        }
        return (int) WORD.matcher(text).results().count();
    }

    private static double round(double v) {
        return Math.round(v * 10.0) / 10.0;
    }
}
