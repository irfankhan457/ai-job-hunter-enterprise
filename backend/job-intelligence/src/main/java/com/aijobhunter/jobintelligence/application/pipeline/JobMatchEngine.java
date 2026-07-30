package com.aijobhunter.jobintelligence.application.pipeline;

import com.aijobhunter.jobintelligence.application.port.ProfileSnapshot;
import com.aijobhunter.jobintelligence.domain.model.JobFamily;
import com.aijobhunter.jobintelligence.domain.model.JobPosting;
import com.aijobhunter.jobintelligence.domain.model.JobSeniority;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/**
 * Deterministic explainable matching between profile and jobs.
 */
@Component
public class JobMatchEngine {

    public record MatchResult(
            double matchScore,
            double priorityScore,
            double interviewProbability,
            List<String> missingSkills,
            List<String> recommendedLearning,
            String explanation,
            Map<String, Double> breakdown) {
    }

    public MatchResult match(ProfileSnapshot profile, JobPosting job, Set<String> jobSkills) {
        Set<String> profileSkills = profile.skillNames() == null
                ? Set.of()
                : profile.skillNames().stream()
                        .map(JobSkillCatalog::normalize)
                        .filter(s -> !s.isBlank())
                        .collect(Collectors.toCollection(LinkedHashSet::new));

        Set<String> required = jobSkills == null ? Set.of() : jobSkills;
        List<String> matched = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        for (String s : required) {
            if (profileSkills.contains(s)) {
                matched.add(s);
            } else {
                missing.add(s);
            }
        }

        double skillScore = required.isEmpty() ? 0.5 : (double) matched.size() / required.size();
        double seniorityScore = seniorityFit(profile.seniority(), job.getSeniority());
        double remoteScore = remoteFit(job);
        double experienceScore = experienceFit(profile.yearsExperience(), job.getExperienceYearsMin());
        double familyScore = familyFit(profile, job);

        double match = clamp(
                skillScore * 0.45
                        + seniorityScore * 0.2
                        + experienceScore * 0.15
                        + familyScore * 0.1
                        + remoteScore * 0.1);

        double interview = clamp(match * 0.7 + skillScore * 0.2 + seniorityScore * 0.1);
        double priority = clamp(
                match * 0.5
                        + (job.isRemoteAllowed() ? 0.15 : 0.05)
                        + (job.getSalaryMax() != null ? 0.15 : 0.05)
                        + interview * 0.2);

        List<String> learning = missing.stream().map(s -> "Learn " + s).limit(10).toList();

        Map<String, Double> breakdown = new LinkedHashMap<>();
        breakdown.put("skills", skillScore);
        breakdown.put("seniority", seniorityScore);
        breakdown.put("experience", experienceScore);
        breakdown.put("family", familyScore);
        breakdown.put("remote", remoteScore);

        String explanation = String.format(
                Locale.ROOT,
                "Match %.0f%%: %d/%d required skills aligned; seniority fit %.0f%%; missing: %s.",
                match * 100,
                matched.size(),
                required.size(),
                seniorityScore * 100,
                missing.isEmpty() ? "none" : String.join(", ", missing));

        return new MatchResult(match, priority, interview, missing, learning, explanation, breakdown);
    }

    private static double seniorityFit(String profileSeniority, JobSeniority job) {
        int p = rankProfile(profileSeniority);
        int j = rankJob(job);
        int diff = Math.abs(p - j);
        if (diff == 0) {
            return 1.0;
        }
        if (diff == 1) {
            return 0.75;
        }
        if (diff == 2) {
            return 0.5;
        }
        return 0.25;
    }

    private static int rankProfile(String s) {
        if (s == null || s.isBlank()) {
            return 3;
        }
        return switch (s.trim().toUpperCase(Locale.ROOT)) {
            case "INTERN" -> 1;
            case "JUNIOR" -> 2;
            case "MID" -> 3;
            case "SENIOR" -> 4;
            case "LEAD" -> 5;
            case "PRINCIPAL" -> 6;
            case "EXECUTIVE" -> 7;
            default -> 3;
        };
    }

    private static int rankJob(JobSeniority s) {
        if (s == null || s == JobSeniority.UNKNOWN) {
            return 3;
        }
        return switch (s) {
            case INTERN -> 1;
            case JUNIOR -> 2;
            case MID -> 3;
            case SENIOR -> 4;
            case LEAD -> 5;
            case PRINCIPAL -> 6;
            case EXECUTIVE -> 7;
            case UNKNOWN -> 3;
        };
    }

    private static double remoteFit(JobPosting job) {
        if (job.isRemoteAllowed()) {
            return 1.0;
        }
        return 0.6;
    }

    private static double experienceFit(Integer years, Integer minYears) {
        if (minYears == null) {
            return 0.7;
        }
        int y = years == null ? 0 : years;
        if (y >= minYears) {
            return 1.0;
        }
        if (y >= minYears - 1) {
            return 0.7;
        }
        return 0.35;
    }

    private static double familyFit(ProfileSnapshot profile, JobPosting job) {
        String headline = ((profile.headline() == null ? "" : profile.headline())
                        + " "
                        + (profile.summary() == null ? "" : profile.summary()))
                .toLowerCase(Locale.ROOT);
        JobFamily f = job.getJobFamily() == null ? JobFamily.OTHER : job.getJobFamily();
        return switch (f) {
            case BACKEND -> headline.contains("backend") || headline.contains("java") || headline.contains("api")
                    ? 1.0
                    : 0.6;
            case FRONTEND -> headline.contains("frontend") || headline.contains("react") ? 1.0 : 0.5;
            case FULLSTACK -> headline.contains("full") ? 1.0 : 0.65;
            case DATA -> headline.contains("data") ? 1.0 : 0.5;
            case ML -> headline.contains("ml") || headline.contains("machine") ? 1.0 : 0.45;
            case DEVOPS -> headline.contains("devops") || headline.contains("sre") || headline.contains("platform")
                    ? 1.0
                    : 0.5;
            case SECURITY -> headline.contains("security") ? 1.0 : 0.4;
            default -> 0.55;
        };
    }

    private static double clamp(double v) {
        return Math.max(0, Math.min(1, v));
    }
}
