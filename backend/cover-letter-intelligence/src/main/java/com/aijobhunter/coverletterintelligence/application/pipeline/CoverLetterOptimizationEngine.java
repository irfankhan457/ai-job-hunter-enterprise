package com.aijobhunter.coverletterintelligence.application.pipeline;

import com.aijobhunter.coverletterintelligence.application.pipeline.CoverLetterOptimizationResult.OptimizationSuggestion;
import com.aijobhunter.coverletterintelligence.application.pipeline.CoverLetterOptimizationResult.QualityScores;
import com.aijobhunter.coverletterintelligence.application.pipeline.CoverLetterOptimizationResult.VersionComparison;
import com.aijobhunter.coverletterintelligence.application.port.acl.CompanySnapshot;
import com.aijobhunter.coverletterintelligence.application.port.acl.JobSnapshot;
import com.aijobhunter.coverletterintelligence.application.port.acl.ProfileSnapshot;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/**
 * Deterministic cover letter optimization engine.
 * Scores quality, compares versions, and produces suggestions without inventing experience.
 * AI may refine wording only via {@link com.aijobhunter.coverletterintelligence.application.port.acl.CoverLetterAIPort}.
 */
@Component
public class CoverLetterOptimizationEngine {

    private static final Pattern WORD = Pattern.compile("[A-Za-z0-9+#./-]{2,}");
    private static final Set<String> STOP = Set.of(
            "the", "and", "for", "with", "that", "this", "from", "your", "you", "are", "our", "will", "have",
            "been", "into", "about", "their", "they", "them", "who", "what", "when", "where", "which");

    public CoverLetterOptimizationResult analyze(
            String body,
            ProfileSnapshot profile,
            JobSnapshot job,
            CompanySnapshot company,
            String compareBody,
            String baseSource,
            String targetSource,
            String baseLabel,
            String targetLabel) {
        if (body == null || body.isBlank()) {
            throw new IllegalArgumentException("cover letter body is required");
        }

        QualityScores scores = score(body, profile, job, company);
        List<OptimizationSuggestion> suggestions = buildSuggestions(body, profile, job, company, scores);

        VersionComparison comparison = null;
        if (compareBody != null && !compareBody.isBlank()) {
            QualityScores compareScores = score(compareBody, profile, job, company);
            comparison = compareVersions(
                    compareBody,
                    body,
                    compareScores,
                    scores,
                    baseSource,
                    targetSource,
                    baseLabel,
                    targetLabel);
        }

        return new CoverLetterOptimizationResult(
                scores,
                suggestions,
                comparison,
                body,
                body,
                Instant.now(),
                "DETERMINISTIC",
                "none",
                null,
                null,
                null,
                0,
                null);
    }

    public QualityScores score(
            String body, ProfileSnapshot profile, JobSnapshot job, CompanySnapshot company) {
        String text = body == null ? "" : body;
        String lower = text.toLowerCase(Locale.ROOT);

        List<String> jobSkills = job == null || job.skills() == null ? List.of() : job.skills();
        List<String> profileSkills = profile == null || profile.skills() == null ? List.of() : profile.skills();

        double skillCoverage = skillCoverage(lower, jobSkills);
        double keywordCoverage = keywordCoverage(lower, job, jobSkills);
        double jobAlignment = jobAlignment(lower, job, skillCoverage, keywordCoverage);
        double companyAlignment = companyAlignment(lower, company, job);
        double ats = atsCompatibility(text, skillCoverage, keywordCoverage);
        double readability = readability(text);
        double tone = professionalTone(text, lower);
        double length = lengthScore(text);
        double grammar = grammarConfidence(text);

        double overall = weightedOverall(
                jobAlignment,
                companyAlignment,
                skillCoverage,
                keywordCoverage,
                ats,
                readability,
                tone,
                length,
                grammar);

        // slight boost when profile skills appear (not inventing — only measuring presence)
        if (!profileSkills.isEmpty()) {
            long present = profileSkills.stream()
                    .filter(s -> s != null && !s.isBlank() && lower.contains(s.toLowerCase(Locale.ROOT)))
                    .count();
            overall = Math.min(100, overall + Math.min(5, present));
        }

        return new QualityScores(
                round(overall),
                round(jobAlignment),
                round(companyAlignment),
                round(skillCoverage),
                round(keywordCoverage),
                round(ats),
                round(readability),
                round(tone),
                round(length),
                round(grammar));
    }

    public VersionComparison compareVersions(
            String baseBody,
            String targetBody,
            QualityScores baseScores,
            QualityScores targetScores,
            String baseSource,
            String targetSource,
            String baseLabel,
            String targetLabel) {
        List<String> baseParas = paragraphs(baseBody);
        List<String> targetParas = paragraphs(targetBody);

        Set<String> baseNorm = baseParas.stream().map(this::norm).collect(Collectors.toCollection(LinkedHashSet::new));
        Set<String> targetNorm =
                targetParas.stream().map(this::norm).collect(Collectors.toCollection(LinkedHashSet::new));

        List<String> added = targetParas.stream()
                .filter(p -> !baseNorm.contains(norm(p)))
                .map(p -> truncate(p, 160))
                .toList();
        List<String> removed = baseParas.stream()
                .filter(p -> !targetNorm.contains(norm(p)))
                .map(p -> truncate(p, 160))
                .toList();

        List<String> changed = new ArrayList<>();
        int n = Math.min(baseParas.size(), targetParas.size());
        for (int i = 0; i < n; i++) {
            if (!norm(baseParas.get(i)).equals(norm(targetParas.get(i)))
                    && !removed.contains(truncate(baseParas.get(i), 160))) {
                changed.add("P"
                        + (i + 1)
                        + ": "
                        + truncate(baseParas.get(i), 80)
                        + " → "
                        + truncate(targetParas.get(i), 80));
            }
        }

        double qualityDelta = round(targetScores.overallQuality() - baseScores.overallQuality());
        double improvement = round(Math.max(0, qualityDelta) + Math.min(20, added.size() * 2.0)
                - Math.min(10, removed.size() * 1.5));

        return new VersionComparison(
                baseLabel == null ? "previous" : baseLabel,
                targetLabel == null ? "current" : targetLabel,
                baseSource,
                targetSource,
                added,
                removed,
                changed,
                improvement,
                qualityDelta);
    }

    private List<OptimizationSuggestion> buildSuggestions(
            String body,
            ProfileSnapshot profile,
            JobSnapshot job,
            CompanySnapshot company,
            QualityScores scores) {
        List<OptimizationSuggestion> out = new ArrayList<>();
        String lower = body.toLowerCase(Locale.ROOT);
        List<String> jobSkills = job == null || job.skills() == null ? List.of() : job.skills();

        for (String skill : jobSkills) {
            if (skill == null || skill.isBlank()) {
                continue;
            }
            if (!lower.contains(skill.toLowerCase(Locale.ROOT))) {
                out.add(new OptimizationSuggestion(
                        "KEYWORD_MISSING_" + skill.toUpperCase(Locale.ROOT).replace(' ', '_'),
                        "KEYWORDS",
                        "Increase " + skill + " keywords if present on your profile",
                        "HIGH",
                        1));
            }
        }

        if (scores.skillCoverage() < 50 && profile != null && profile.skills() != null) {
            List<String> missingOnLetter = profile.skills().stream()
                    .filter(s -> s != null && !s.isBlank() && !lower.contains(s.toLowerCase(Locale.ROOT)))
                    .limit(3)
                    .toList();
            for (String s : missingOnLetter) {
                if (jobSkills.stream().anyMatch(js -> js != null && js.equalsIgnoreCase(s))) {
                    out.add(new OptimizationSuggestion(
                            "MENTION_SKILL_EARLIER",
                            "STRUCTURE",
                            "Mention " + s + " experience earlier in the opening or skills section",
                            "MEDIUM",
                            2));
                }
            }
        }

        List<String> paras = paragraphs(body);
        if (!paras.isEmpty() && paras.get(0).length() < 40) {
            out.add(new OptimizationSuggestion(
                    "IMPROVE_OPENING", "STRUCTURE", "Improve opening — make the first paragraph more specific", "MEDIUM", 3));
        }
        if (scores.professionalTone() < 70) {
            out.add(new OptimizationSuggestion(
                    "STRENGTHEN_CLOSING",
                    "TONE",
                    "Strengthen closing with a clear call to action and professional sign-off",
                    "MEDIUM",
                    3));
        }
        if (hasRepetition(body)) {
            out.add(new OptimizationSuggestion(
                    "REDUCE_REPETITION", "STYLE", "Reduce repetition of phrases across paragraphs", "LOW", 4));
        }
        if (profile != null
                && profile.yearsExperience() != null
                && profile.yearsExperience() >= 5
                && !lower.contains("lead")
                && !lower.contains("mentor")
                && !lower.contains("ownership")) {
            out.add(new OptimizationSuggestion(
                    "HIGHLIGHT_LEADERSHIP",
                    "CONTENT",
                    "Highlight leadership or ownership themes grounded in your experience level",
                    "LOW",
                    5));
        }
        if (scores.keywordCoverage() < 60 || scores.atsCompatibility() < 65) {
            out.add(new OptimizationSuggestion(
                    "ATS_KEYWORD_DENSITY",
                    "ATS",
                    "Improve ATS keyword density using role-relevant terms already on your profile/job",
                    "HIGH",
                    1));
        }
        if (scores.lengthScore() < 60) {
            out.add(new OptimizationSuggestion(
                    "ADJUST_LENGTH",
                    "LENGTH",
                    "Adjust length toward a concise 250–400 word professional letter",
                    "MEDIUM",
                    4));
        }
        if (company != null
                && company.name() != null
                && !company.name().isBlank()
                && !lower.contains(company.name().toLowerCase(Locale.ROOT))) {
            out.add(new OptimizationSuggestion(
                    "MENTION_COMPANY",
                    "COMPANY",
                    "Mention " + company.name() + " explicitly to improve company alignment",
                    "HIGH",
                    2));
        }
        if (job != null && job.title() != null && !job.title().isBlank() && !lower.contains(job.title().toLowerCase(Locale.ROOT))) {
            out.add(new OptimizationSuggestion(
                    "MENTION_ROLE", "JOB", "Reference the " + job.title() + " role title earlier", "MEDIUM", 2));
        }

        if (out.isEmpty()) {
            out.add(new OptimizationSuggestion(
                    "POLISH_WORDING",
                    "STYLE",
                    "Overall quality is solid — polish wording for flow without adding new claims",
                    "LOW",
                    6));
        }
        return List.copyOf(out);
    }

    private double skillCoverage(String lower, List<String> jobSkills) {
        if (jobSkills.isEmpty()) {
            return 70;
        }
        long hit = jobSkills.stream()
                .filter(s -> s != null && !s.isBlank() && lower.contains(s.toLowerCase(Locale.ROOT)))
                .count();
        return 100.0 * hit / jobSkills.size();
    }

    private double keywordCoverage(String lower, JobSnapshot job, List<String> jobSkills) {
        Set<String> keywords = new LinkedHashSet<>();
        for (String s : jobSkills) {
            if (s != null && !s.isBlank()) {
                keywords.add(s.toLowerCase(Locale.ROOT));
            }
        }
        if (job != null && job.title() != null) {
            Arrays.stream(job.title().toLowerCase(Locale.ROOT).split("\\s+"))
                    .filter(w -> w.length() > 2 && !STOP.contains(w))
                    .forEach(keywords::add);
        }
        if (keywords.isEmpty()) {
            return 65;
        }
        long hit = keywords.stream().filter(lower::contains).count();
        return 100.0 * hit / keywords.size();
    }

    private double jobAlignment(String lower, JobSnapshot job, double skillCoverage, double keywordCoverage) {
        double base = 0.55 * skillCoverage + 0.35 * keywordCoverage;
        if (job != null && job.title() != null && !job.title().isBlank()
                && lower.contains(job.title().toLowerCase(Locale.ROOT))) {
            base += 10;
        }
        if (job != null && job.company() != null && !job.company().isBlank()
                && lower.contains(job.company().toLowerCase(Locale.ROOT))) {
            base += 5;
        }
        return Math.min(100, base);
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
            if (company.domain() != null && !company.domain().isBlank()
                    && lower.contains(company.domain().toLowerCase(Locale.ROOT))) {
                score += 5;
            }
        } else if (job != null && job.company() != null && !job.company().isBlank()
                && lower.contains(job.company().toLowerCase(Locale.ROOT))) {
            score += 30;
        } else {
            score = 55;
        }
        return Math.min(100, score);
    }

    private double atsCompatibility(String text, double skillCoverage, double keywordCoverage) {
        double score = 0.4 * skillCoverage + 0.4 * keywordCoverage;
        if (!text.contains("<") && !text.contains("{") && !text.contains("[")) {
            score += 10;
        }
        if (text.length() > 100 && text.length() < 4000) {
            score += 10;
        }
        long special = text.chars().filter(c -> !Character.isLetterOrDigit(c) && !Character.isWhitespace(c)).count();
        if (special < text.length() * 0.08) {
            score += 5;
        }
        return Math.min(100, score);
    }

    private double readability(String text) {
        List<String> sentences = Arrays.stream(text.split("[.!?]+"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
        if (sentences.isEmpty()) {
            return 40;
        }
        double avgWords = sentences.stream()
                .mapToInt(s -> s.split("\\s+").length)
                .average()
                .orElse(20);
        // ideal ~12–22 words/sentence
        if (avgWords >= 12 && avgWords <= 22) {
            return 90;
        }
        if (avgWords >= 8 && avgWords <= 28) {
            return 75;
        }
        if (avgWords >= 5 && avgWords <= 35) {
            return 60;
        }
        return 45;
    }

    private double professionalTone(String text, String lower) {
        double score = 50;
        if (lower.startsWith("dear ")) {
            score += 15;
        }
        if (lower.contains("sincerely") || lower.contains("regards") || lower.contains("respectfully")) {
            score += 15;
        }
        if (lower.contains("i am writing") || lower.contains("i am interested") || lower.contains("express my interest")) {
            score += 10;
        }
        String[] slang = {"gonna", "wanna", "lol", "omg", "hey there", "sup "};
        for (String s : slang) {
            if (lower.contains(s)) {
                score -= 15;
            }
        }
        if (text.contains("!")) {
            score -= 5;
        }
        return Math.max(0, Math.min(100, score));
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

    private double grammarConfidence(String text) {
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
            if (Character.isUpperCase(t.charAt(0)) || t.startsWith("Dear") || t.startsWith("Sincerely")) {
                capsOk++;
            }
        }
        if (total > 0) {
            score = 50 + 40.0 * capsOk / total;
        }
        if (text.contains("  ")) {
            score -= 5;
        }
        if (!text.contains(".") && !text.contains("!")) {
            score -= 10;
        }
        return Math.max(0, Math.min(100, score));
    }

    private double weightedOverall(
            double jobAlignment,
            double companyAlignment,
            double skillCoverage,
            double keywordCoverage,
            double ats,
            double readability,
            double tone,
            double length,
            double grammar) {
        return jobAlignment * 0.18
                + companyAlignment * 0.10
                + skillCoverage * 0.16
                + keywordCoverage * 0.12
                + ats * 0.12
                + readability * 0.10
                + tone * 0.08
                + length * 0.08
                + grammar * 0.06;
    }

    private static int wordCount(String text) {
        if (text == null || text.isBlank()) {
            return 0;
        }
        return (int) WORD.matcher(text).results().count();
    }

    private List<String> paragraphs(String body) {
        if (body == null || body.isBlank()) {
            return List.of();
        }
        return Arrays.stream(body.split("\\R\\s*\\R+"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }

    private String norm(String s) {
        return s == null ? "" : s.toLowerCase(Locale.ROOT).replaceAll("\\s+", " ").trim();
    }

    private static String truncate(String s, int max) {
        if (s == null) {
            return "";
        }
        String t = s.replaceAll("\\s+", " ").trim();
        return t.length() <= max ? t : t.substring(0, max - 1) + "…";
    }

    private boolean hasRepetition(String body) {
        List<String> paras = paragraphs(body);
        if (paras.size() < 2) {
            return false;
        }
        Set<String> seen = new LinkedHashSet<>();
        for (String p : paras) {
            String n = norm(p);
            if (n.length() < 20) {
                continue;
            }
            // check overlapping 5-word phrases
            String[] words = n.split("\\s+");
            if (words.length < 5) {
                continue;
            }
            for (int i = 0; i <= words.length - 5; i++) {
                String phrase = String.join(" ", Arrays.copyOfRange(words, i, i + 5));
                if (!seen.add(phrase)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static double round(double v) {
        return Math.round(v * 10.0) / 10.0;
    }
}
