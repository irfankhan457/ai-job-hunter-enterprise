package com.aijobhunter.matching.scoring;

import com.aijobhunter.common.port.JobQueryPort.JobSnapshot;
import com.aijobhunter.common.port.ProfileQueryPort.ProfileSnapshot;
import com.aijobhunter.common.text.TextNormalizer;
import com.aijobhunter.matching.domain.MatchScoreBreakdown;
import com.aijobhunter.matching.domain.MatchScorer;
import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/**
 * Pure domain scoring algorithm. Depends only on snapshots and text utilities.
 *
 * Weights: skills 40, title 20, location/remote 15, seniority 15, salary 10.
 */
@Component
public class JobMatchScorer implements MatchScorer {

    public enum Seniority {
        INTERN,
        JUNIOR,
        MID,
        SENIOR,
        LEAD,
        PRINCIPAL,
        EXECUTIVE
    }

    @Override
    public MatchScoreBreakdown score(ProfileSnapshot profile, JobSnapshot job) {
        double skills = skillsScore(profile, job) * 40.0;
        double title = titleScore(profile, job) * 20.0;
        double location = locationScore(profile, job) * 15.0;
        double seniority = seniorityScore(profile, job) * 15.0;
        double salary = salaryScore(profile, job) * 10.0;
        double total = round(skills + title + location + seniority + salary);
        return new MatchScoreBreakdown(
                round(skills), round(title), round(location), round(seniority), round(salary), total);
    }

    private double skillsScore(ProfileSnapshot profile, JobSnapshot job) {
        Set<String> profileSkills = profile.skillNames().stream()
                .map(TextNormalizer::normalize)
                .filter(s -> !s.isBlank())
                .collect(Collectors.toSet());
        if (profileSkills.isEmpty()) {
            return TextNormalizer.jaccard(
                    TextNormalizer.tokenize(nullToEmpty(profile.resumeText()) + " " + nullToEmpty(profile.summary())),
                    TextNormalizer.tokenize(job.toMatchText()));
        }
        String jobText = TextNormalizer.normalize(job.toMatchText());
        long hits = profileSkills.stream().filter(jobText::contains).count();
        return Math.min(1.0, (double) hits / (double) profileSkills.size());
    }

    private double titleScore(ProfileSnapshot profile, JobSnapshot job) {
        String headline = nullToEmpty(profile.headline());
        Set<String> a = TextNormalizer.tokenize(headline);
        Set<String> b = TextNormalizer.tokenize(job.title());
        double jaccard = TextNormalizer.jaccard(a, b);
        if (jaccard > 0) {
            return jaccard;
        }
        long overlap = a.stream().filter(b::contains).count();
        if (a.isEmpty()) {
            return 0.2;
        }
        return Math.min(1.0, overlap / (double) a.size());
    }

    private double locationScore(ProfileSnapshot profile, JobSnapshot job) {
        String pref = profile.remotePreference() == null ? "ANY" : profile.remotePreference();
        if ("ANY".equalsIgnoreCase(pref)) {
            return 1.0;
        }
        if ("REMOTE".equalsIgnoreCase(pref)) {
            return job.remoteAllowed() ? 1.0 : 0.2;
        }
        if ("ONSITE".equalsIgnoreCase(pref)) {
            if (job.remoteAllowed() && (job.location() == null || job.location().isBlank())) {
                return 0.4;
            }
            return locationOverlap(profile.location(), job.location());
        }
        if (job.remoteAllowed()) {
            return 0.85;
        }
        return locationOverlap(profile.location(), job.location());
    }

    private double locationOverlap(String profileLoc, String jobLoc) {
        if (profileLoc == null || profileLoc.isBlank() || jobLoc == null || jobLoc.isBlank()) {
            return 0.5;
        }
        return TextNormalizer.jaccard(TextNormalizer.tokenize(profileLoc), TextNormalizer.tokenize(jobLoc));
    }

    private double seniorityScore(ProfileSnapshot profile, JobSnapshot job) {
        Seniority candidate = parseSeniority(profile.seniority(), profile.headline());
        Seniority jobLevel = parseSeniority(job.seniority(), job.title() + " " + job.description());
        int distance = Math.abs(candidate.ordinal() - jobLevel.ordinal());
        return switch (distance) {
            case 0 -> 1.0;
            case 1 -> 0.75;
            case 2 -> 0.45;
            default -> 0.2;
        };
    }

    private double salaryScore(ProfileSnapshot profile, JobSnapshot job) {
        Integer desiredMin = profile.desiredSalaryMin();
        Integer jobMax = job.salaryMax();
        Integer jobMin = job.salaryMin();
        if (desiredMin == null || (jobMax == null && jobMin == null)) {
            return 0.6;
        }
        int offered = jobMax != null ? jobMax : jobMin;
        if (offered >= desiredMin) {
            return 1.0;
        }
        double ratio = offered / (double) desiredMin;
        return Math.max(0.0, Math.min(1.0, ratio));
    }

    public static Seniority parseSeniority(String explicit, String text) {
        String hay = ((explicit == null ? "" : explicit) + " " + (text == null ? "" : text)).toLowerCase(Locale.ROOT);
        if (containsAny(hay, "intern", "internship")) {
            return Seniority.INTERN;
        }
        if (containsAny(hay, "junior", "jr ", "entry level", "entry-level", "graduate")) {
            return Seniority.JUNIOR;
        }
        if (containsAny(hay, "principal", "staff engineer", "distinguished")) {
            return Seniority.PRINCIPAL;
        }
        if (containsAny(hay, "director", "vp ", "vice president", "cto", "ceo", "chief ")) {
            return Seniority.EXECUTIVE;
        }
        if (containsAny(hay, "lead", "manager", "head of")) {
            return Seniority.LEAD;
        }
        if (containsAny(hay, "senior", "sr ", "sr.")) {
            return Seniority.SENIOR;
        }
        if (containsAny(hay, "mid", "intermediate")) {
            return Seniority.MID;
        }
        return Seniority.MID;
    }

    private static boolean containsAny(String hay, String... needles) {
        return Arrays.stream(needles).anyMatch(hay::contains);
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private static double round(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
