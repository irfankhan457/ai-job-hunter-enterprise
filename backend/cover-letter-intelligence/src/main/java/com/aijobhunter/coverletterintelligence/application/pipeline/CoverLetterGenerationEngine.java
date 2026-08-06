package com.aijobhunter.coverletterintelligence.application.pipeline;

import com.aijobhunter.coverletterintelligence.application.port.acl.ApplicationSnapshot;
import com.aijobhunter.coverletterintelligence.application.port.acl.CompanySnapshot;
import com.aijobhunter.coverletterintelligence.application.port.acl.JobSnapshot;
import com.aijobhunter.coverletterintelligence.application.port.acl.ProfileSnapshot;
import com.aijobhunter.coverletterintelligence.domain.model.Language;
import com.aijobhunter.coverletterintelligence.domain.model.Tone;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/**
 * Deterministic cover letter structure engine.
 * Builds fixed sections from ACL snapshots only. Never invents experience.
 * AI may enrich wording later via {@link com.aijobhunter.coverletterintelligence.application.port.acl.CoverLetterAIPort}.
 */
@Component
public class CoverLetterGenerationEngine {

    public CoverLetterDraft generate(
            ProfileSnapshot profile,
            JobSnapshot job,
            CompanySnapshot company,
            ApplicationSnapshot application,
            Tone tone,
            Language language) {
        if (profile == null) {
            throw new IllegalArgumentException("profile snapshot is required");
        }
        if (job == null) {
            throw new IllegalArgumentException("job snapshot is required");
        }

        Tone effectiveTone = tone == null ? Tone.PROFESSIONAL : tone;
        Language effectiveLanguage = language == null ? Language.EN : language;

        String companyName = resolveCompanyName(company, job);
        List<String> matched = matchSkills(profile.skills(), job.skills());

        String greeting = buildGreeting(companyName);
        String opening = buildOpening(profile, job, companyName);
        String experienceSummary = buildExperienceSummary(profile);
        String matchingSkills = buildMatchingSkills(matched, job);
        String achievements = buildAchievements(profile);
        String companyAlignment = buildCompanyAlignment(profile, company, job, companyName);
        String closing = buildClosing(profile, effectiveTone, application);

        double confidence = computeConfidence(profile, job, company, matched);

        return new CoverLetterDraft(
                greeting,
                opening,
                experienceSummary,
                matchingSkills,
                achievements,
                companyAlignment,
                closing,
                matched,
                confidence,
                Instant.now(),
                "DETERMINISTIC",
                effectiveTone,
                effectiveLanguage,
                "none",
                null,
                null,
                null,
                0);
    }

    private static String buildGreeting(String companyName) {
        if (companyName != null && !companyName.isBlank()) {
            return "Dear " + companyName + " Hiring Team,";
        }
        return "Dear Hiring Manager,";
    }

    private static String buildOpening(ProfileSnapshot profile, JobSnapshot job, String companyName) {
        String name = blankTo(profile.displayName(), "I");
        String role = blankTo(job.title(), "this role");
        String org = blankTo(companyName, "your organization");
        String headline = profile.headline() == null || profile.headline().isBlank()
                ? ""
                : " As a " + profile.headline().trim() + ",";
        if ("I".equals(name)) {
            return "I am writing to express my interest in the " + role + " position at " + org + "." + headline
                    + " I would welcome the opportunity to contribute to your team.";
        }
        return "My name is " + name + ", and I am writing to express my interest in the " + role + " position at "
                + org + "." + headline + " I would welcome the opportunity to contribute to your team.";
    }

    private static String buildExperienceSummary(ProfileSnapshot profile) {
        Integer years = profile.yearsExperience();
        String headline = profile.headline();
        if (years != null && years > 0 && headline != null && !headline.isBlank()) {
            return "I bring " + years + " years of professional experience as a " + headline.trim()
                    + ", with a track record aligned to the responsibilities of this role.";
        }
        if (years != null && years > 0) {
            return "I bring " + years
                    + " years of professional experience relevant to this opportunity, grounded in the skills and outcomes listed on my profile.";
        }
        if (headline != null && !headline.isBlank()) {
            return "As a " + headline.trim()
                    + ", I am prepared to apply my background to the priorities of this role without overstating credentials beyond my profile.";
        }
        return "My background, as reflected on my profile, positions me to contribute to this role with focus and professionalism.";
    }

    private static String buildMatchingSkills(List<String> matched, JobSnapshot job) {
        if (matched.isEmpty()) {
            if (job.skills() == null || job.skills().isEmpty()) {
                return "I am prepared to apply the skills listed on my profile to the requirements of this role."
                        + " Where specific job skills were not listed, I will align quickly using my documented strengths.";
            }
            return "I am prepared to apply the skills listed on my profile to the requirements of this role.";
        }
        String skillCsv = matched.stream().limit(8).collect(Collectors.joining(", "));
        return "My profile demonstrates direct overlap with this role's requirements, including: " + skillCsv + ".";
    }

    private static String buildAchievements(ProfileSnapshot profile) {
        List<String> parts = new ArrayList<>();
        Integer years = profile.yearsExperience();
        if (years != null && years >= 5) {
            parts.add("sustained professional growth across " + years + " years");
        } else if (years != null && years > 0) {
            parts.add(years + " years of hands-on experience");
        }
        if (profile.skills() != null && profile.skills().size() >= 5) {
            parts.add("a broad skill inventory of " + profile.skills().size() + " listed competencies");
        } else if (profile.skills() != null && !profile.skills().isEmpty()) {
            parts.add("documented proficiency in " + String.join(", ", profile.skills().stream().limit(5).toList()));
        }
        if (profile.headline() != null && !profile.headline().isBlank()) {
            parts.add("a clear professional focus as " + profile.headline().trim());
        }
        if (parts.isEmpty()) {
            return "I focus on delivering reliable outcomes and continuous improvement, based solely on the experience captured in my profile.";
        }
        return "Highlights grounded in my profile include " + String.join("; ", parts) + ".";
    }

    private static String buildCompanyAlignment(
            ProfileSnapshot profile, CompanySnapshot company, JobSnapshot job, String companyName) {
        StringBuilder sb = new StringBuilder();
        sb.append("I am particularly interested in contributing at ")
                .append(blankTo(companyName, "your organization"));
        if (company != null && company.industry() != null && !company.industry().isBlank()) {
            sb.append(", operating in the ").append(company.industry().trim()).append(" space");
        }
        if (job.title() != null && !job.title().isBlank()) {
            sb.append(", and the ").append(job.title().trim()).append(" mandate resonates with my background");
        }
        if (profile.headline() != null && !profile.headline().isBlank()) {
            sb.append(" as a ").append(profile.headline().trim());
        }
        sb.append(".");
        return sb.toString();
    }

    private static String buildClosing(
            ProfileSnapshot profile, Tone tone, ApplicationSnapshot application) {
        String thanks = switch (tone) {
            case CONFIDENT -> "I am confident I can add value quickly and would welcome a conversation.";
            case WARM -> "Thank you for your time — I would love to discuss how I can help.";
            case CONCISE -> "Thank you for your consideration. I welcome a brief conversation about fit.";
            case FORMAL -> "I remain at your disposal for any further information you may require.";
            case ENTHUSIASTIC -> "I am excited about this opportunity and look forward to speaking with you.";
            default -> "Thank you for considering my application. I look forward to the possibility of contributing to your team.";
        };
        if (application != null && application.status() != null && !application.status().isBlank()) {
            return thanks + " (Application status on file: " + application.status().trim() + ".)"
                    + "\n\nSincerely,\n"
                    + blankTo(profile.displayName(), "Applicant");
        }
        return thanks + "\n\nSincerely,\n" + blankTo(profile.displayName(), "Applicant");
    }

    private static List<String> matchSkills(List<String> profileSkills, List<String> jobSkills) {
        if (profileSkills == null || profileSkills.isEmpty() || jobSkills == null || jobSkills.isEmpty()) {
            return List.of();
        }
        Set<String> jobNorm = new LinkedHashSet<>();
        for (String s : jobSkills) {
            if (s != null && !s.isBlank()) {
                jobNorm.add(s.trim().toLowerCase(Locale.ROOT));
            }
        }
        List<String> matched = new ArrayList<>();
        Set<String> seen = new LinkedHashSet<>();
        for (String s : profileSkills) {
            if (s == null || s.isBlank()) {
                continue;
            }
            String norm = s.trim().toLowerCase(Locale.ROOT);
            if (jobNorm.contains(norm) && seen.add(norm)) {
                matched.add(s.trim());
            }
        }
        return List.copyOf(matched);
    }

    private static String resolveCompanyName(CompanySnapshot company, JobSnapshot job) {
        if (company != null && company.name() != null && !company.name().isBlank()) {
            return company.name().trim();
        }
        if (job != null && job.company() != null && !job.company().isBlank()) {
            return job.company().trim();
        }
        return null;
    }

    private static double computeConfidence(
            ProfileSnapshot profile, JobSnapshot job, CompanySnapshot company, List<String> matched) {
        double score = 0.35;
        if (profile.displayName() != null && !profile.displayName().isBlank()) {
            score += 0.1;
        }
        if (profile.yearsExperience() != null && profile.yearsExperience() > 0) {
            score += 0.1;
        }
        if (profile.skills() != null && !profile.skills().isEmpty()) {
            score += 0.1;
        }
        if (job.title() != null && !job.title().isBlank()) {
            score += 0.1;
        }
        if (!matched.isEmpty()) {
            score += Math.min(0.2, 0.05 * matched.size());
        }
        if (company != null) {
            score += 0.05;
        }
        return Math.min(1.0, score);
    }

    private static String blankTo(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value.trim();
    }
}
