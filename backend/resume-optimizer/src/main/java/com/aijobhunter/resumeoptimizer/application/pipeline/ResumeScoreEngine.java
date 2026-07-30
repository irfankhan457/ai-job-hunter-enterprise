package com.aijobhunter.resumeoptimizer.application.pipeline;

import com.aijobhunter.resumeoptimizer.domain.model.OptimizedResume;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

/**
 * Deterministic resume scoring for ATS / job keyword alignment (before & after optimization).
 */
@Component
public class ResumeScoreEngine {

    public record ScoreResult(double overallScore, double keywordCoverage, Set<String> presentKeywords, Set<String> missingKeywords) {
    }

    public ScoreResult score(OptimizedResume resume, Set<String> jobKeywords) {
        Set<String> keywords = jobKeywords == null ? Set.of() : jobKeywords;
        if (keywords.isEmpty()) {
            double structural = structuralScore(resume);
            return new ScoreResult(round(structural * 0.85), 1.0, Set.of(), Set.of());
        }

        String blob = flatten(resume).toLowerCase(Locale.ROOT);
        Set<String> present = new LinkedHashSet<>();
        Set<String> missing = new LinkedHashSet<>();
        for (String kw : keywords) {
            String n = AtsKeywordCatalog.normalize(kw);
            if (n.isBlank()) {
                continue;
            }
            if (blob.contains(n) || tokenPresent(blob, n)) {
                present.add(n);
            } else {
                missing.add(n);
            }
        }

        double coverage = keywords.isEmpty() ? 1.0 : (double) present.size() / keywords.size();
        double structural = structuralScore(resume);
        double achievement = achievementSignal(resume);
        double overall = 0.55 * coverage + 0.30 * structural + 0.15 * achievement;
        return new ScoreResult(round(overall), round(coverage), present, missing);
    }

    private static double structuralScore(OptimizedResume resume) {
        double s = 0;
        if (notBlank(resume.getDisplayName())) {
            s += 0.1;
        }
        if (notBlank(resume.getHeadline())) {
            s += 0.15;
        }
        if (notBlank(resume.getSummary()) && resume.getSummary().length() >= 40) {
            s += 0.25;
        } else if (notBlank(resume.getSummary())) {
            s += 0.1;
        }
        if (!resume.getSkills().isEmpty()) {
            s += Math.min(0.25, resume.getSkills().size() * 0.03);
        }
        if (!resume.getExperiences().isEmpty()) {
            s += Math.min(0.2, resume.getExperiences().size() * 0.07);
        }
        if (!resume.getAchievements().isEmpty()) {
            s += 0.05;
        }
        return Math.min(1.0, s);
    }

    private static double achievementSignal(OptimizedResume resume) {
        int hits = 0;
        int total = 0;
        for (var exp : resume.getExperiences()) {
            String b = exp.enhancedBullets() == null ? "" : exp.enhancedBullets().toLowerCase(Locale.ROOT);
            total++;
            if (b.matches(".*\\d+%.*") || b.contains("increased") || b.contains("reduced") || b.contains("improved")
                    || b.contains("led ") || b.contains("delivered")) {
                hits++;
            }
        }
        for (String a : resume.getAchievements()) {
            total++;
            String b = a == null ? "" : a.toLowerCase(Locale.ROOT);
            if (b.matches(".*\\d+%.*") || b.contains("increased") || b.contains("reduced") || b.contains("improved")) {
                hits++;
            }
        }
        if (total == 0) {
            return 0.3;
        }
        return (double) hits / total;
    }

    private static String flatten(OptimizedResume r) {
        StringBuilder sb = new StringBuilder();
        append(sb, r.getDisplayName());
        append(sb, r.getHeadline());
        append(sb, r.getSummary());
        append(sb, r.getLocation());
        for (String skill : r.getSkills()) {
            append(sb, skill);
        }
        for (var exp : r.getExperiences()) {
            append(sb, exp.title());
            append(sb, exp.company());
            append(sb, exp.enhancedBullets());
        }
        for (String a : r.getAchievements()) {
            append(sb, a);
        }
        for (String k : r.getAtsKeywords()) {
            append(sb, k);
        }
        return sb.toString();
    }

    private static void append(StringBuilder sb, String v) {
        if (v != null && !v.isBlank()) {
            sb.append(' ').append(v);
        }
    }

    private static boolean tokenPresent(String blob, String token) {
        return Pattern.compile("\\b" + Pattern.quote(token) + "\\b", Pattern.CASE_INSENSITIVE)
                .matcher(blob)
                .find();
    }

    private static boolean notBlank(String s) {
        return s != null && !s.isBlank();
    }

    private static double round(double v) {
        return Math.round(v * 1000.0) / 1000.0;
    }
}
