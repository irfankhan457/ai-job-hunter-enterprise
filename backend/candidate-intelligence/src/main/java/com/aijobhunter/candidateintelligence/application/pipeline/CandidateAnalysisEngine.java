package com.aijobhunter.candidateintelligence.application.pipeline;

import com.aijobhunter.candidateintelligence.domain.model.AnalysisStatus;
import com.aijobhunter.candidateintelligence.domain.model.CandidateIntelligenceReport;
import com.aijobhunter.candidateintelligence.domain.model.CandidateIntelligenceReport.TimelineEntry;
import com.aijobhunter.candidateintelligence.domain.model.CareerDomain;
import com.aijobhunter.candidateintelligence.domain.model.RoleFamily;
import com.aijobhunter.candidateintelligence.application.port.ProfileSnapshot;
import com.aijobhunter.candidateintelligence.application.port.ProfileSnapshot.EducationSnapshot;
import com.aijobhunter.candidateintelligence.application.port.ProfileSnapshot.ExperienceSnapshot;
import com.aijobhunter.candidateintelligence.application.port.ProfileSnapshot.ProjectSnapshot;
import com.aijobhunter.candidateintelligence.application.port.ProfileSnapshot.SkillSnapshot;
import com.aijobhunter.candidateintelligence.domain.model.SeniorityBand;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/**
 * Deterministic career intelligence pipeline (does not call AI providers).
 */
@Component
public class CandidateAnalysisEngine {

    public CandidateIntelligenceReport analyze(ProfileSnapshot profile) {
        CandidateIntelligenceReport report = new CandidateIntelligenceReport();
        report.setProfileId(profile.id());
        report.setStatus(AnalysisStatus.SUCCEEDED);
        report.audit("pipeline.start profileId=" + profile.id());

        // 1+7 skill normalization + duplicate removal
        normalizeSkills(profile, report);

        // 2 technology taxonomy + 16 technical stack grouping
        buildTaxonomyAndStacks(report);

        // 4 role + 3 domain + 17 specialization
        classifyRoleDomain(profile, report);

        // 5 seniority
        estimateSeniority(profile, report);

        // 6 missing skills
        detectMissingSkills(report);

        // 9 career timeline
        buildTimeline(profile, report);

        // 10, 14, 15 scores
        score(profile, report);

        // 11 weaknesses + 12 recommended learning + 13 ATS keywords
        weaknessesAndRecommendations(report);

        // 8 deterministic summary (AI may enrich later)
        report.setCandidateSummary(buildDeterministicSummary(profile, report));
        report.audit("pipeline.complete skills=" + report.getNormalizedSkills().size());
        return report;
    }

    private void normalizeSkills(ProfileSnapshot profile, CandidateIntelligenceReport report) {
        Set<String> seen = new LinkedHashSet<>();
        List<String> dups = new ArrayList<>();
        for (SkillSnapshot skill : profile.skills() == null ? List.<SkillSnapshot>of() : profile.skills()) {
            String norm = SkillTaxonomyCatalog.normalizeToken(skill.name());
            if (norm.isBlank()) {
                continue;
            }
            if (!seen.add(norm)) {
                dups.add(skill.name());
            }
        }
        // also parse technologies from projects
        if (profile.projects() != null) {
            for (var p : profile.projects()) {
                if (p.technologies() == null) {
                    continue;
                }
                for (String part : p.technologies().split("[,;/|]")) {
                    String norm = SkillTaxonomyCatalog.normalizeToken(part);
                    if (!norm.isBlank() && !seen.add(norm)) {
                        dups.add(part.trim());
                    }
                }
            }
        }
        report.getNormalizedSkills().addAll(seen);
        report.getDuplicateSkillsRemoved().addAll(dups);
        report.audit("skills.normalized count=" + seen.size() + " duplicatesRemoved=" + dups.size());
    }

    private void buildTaxonomyAndStacks(CandidateIntelligenceReport report) {
        Map<String, List<String>> taxonomy = SkillTaxonomyCatalog.emptyTaxonomy();
        for (String skill : report.getNormalizedSkills()) {
            String cat = SkillTaxonomyCatalog.categoryOf(skill);
            taxonomy.computeIfAbsent(cat, k -> new ArrayList<>()).add(skill);
        }
        report.getTechnologyTaxonomy().putAll(taxonomy);

        Map<String, List<String>> stacks = new LinkedHashMap<>();
        stacks.put("backend", intersect(report.getNormalizedSkills(), Set.of("java", "spring", "python", "go", "nodejs", "csharp")));
        stacks.put("frontend", intersect(report.getNormalizedSkills(), Set.of("javascript", "typescript", "react", "angular", "vue")));
        stacks.put("data", intersect(report.getNormalizedSkills(), Set.of("python", "spark", "kafka", "pandas", "sql", "postgresql")));
        stacks.put("cloud", intersect(report.getNormalizedSkills(), Set.of("amazon web services", "google cloud", "azure", "kubernetes", "docker", "terraform")));
        report.getTechnicalStackGroups().putAll(stacks);
        report.audit("taxonomy.built categories=" + taxonomy.size());
    }

    private void classifyRoleDomain(ProfileSnapshot profile, CandidateIntelligenceReport report) {
        Set<String> skills = new LinkedHashSet<>(report.getNormalizedSkills());
        String headline = safe(profile.headline()) + " " + safe(profile.summary());
        for (ExperienceSnapshot e : profile.experiences() == null ? List.<ExperienceSnapshot>of() : profile.experiences()) {
            headline += " " + safe(e.title()) + " " + safe(e.description());
        }
        String text = headline.toLowerCase(Locale.ROOT);

        RoleFamily role = RoleFamily.OTHER;
        if (containsAny(text, "manager", "director", "head of eng")) {
            role = RoleFamily.ENGINEERING_MANAGER;
        } else if (containsAny(text, "product manager", "pm ")) {
            role = RoleFamily.PRODUCT_MANAGER;
        } else if (skills.contains("pytorch") || skills.contains("machine learning") || containsAny(text, "ml engineer", "machine learning")) {
            role = RoleFamily.ML_ENGINEER;
        } else if (skills.contains("spark") || skills.contains("airflow") || containsAny(text, "data engineer")) {
            role = RoleFamily.DATA_ENGINEER;
        } else if (skills.contains("kubernetes") || skills.contains("terraform") || containsAny(text, "devops", "sre", "platform")) {
            role = RoleFamily.DEVOPS_ENGINEER;
        } else if (skills.contains("owasp") || containsAny(text, "security engineer", "appsec")) {
            role = RoleFamily.SECURITY_ENGINEER;
        } else if (skills.contains("react") || skills.contains("angular") || skills.contains("vue")) {
            if (skills.contains("java") || skills.contains("spring") || skills.contains("nodejs")) {
                role = RoleFamily.FULLSTACK_ENGINEER;
            } else {
                role = RoleFamily.FRONTEND_ENGINEER;
            }
        } else if (skills.contains("java") || skills.contains("spring") || skills.contains("go") || containsAny(text, "backend")) {
            role = RoleFamily.BACKEND_ENGINEER;
        } else if (skills.contains("javascript") || skills.contains("typescript")) {
            role = RoleFamily.FULLSTACK_ENGINEER;
        }
        report.setPrimaryRole(role);

        CareerDomain domain = switch (role) {
            case ML_ENGINEER, DATA_ENGINEER -> CareerDomain.DATA_AI;
            case DEVOPS_ENGINEER -> CareerDomain.CLOUD_DEVOPS;
            case SECURITY_ENGINEER -> CareerDomain.SECURITY;
            case PRODUCT_MANAGER -> CareerDomain.PRODUCT_DESIGN;
            case ENGINEERING_MANAGER, BACKEND_ENGINEER, FRONTEND_ENGINEER, FULLSTACK_ENGINEER ->
                    CareerDomain.SOFTWARE_ENGINEERING;
            default -> CareerDomain.GENERAL;
        };
        report.setPrimaryDomain(domain);

        String specialization = role.name().toLowerCase(Locale.ROOT).replace('_', ' ');
        if (!report.getTechnicalStackGroups().getOrDefault("cloud", List.of()).isEmpty()
                && role == RoleFamily.BACKEND_ENGINEER) {
            specialization = "cloud backend";
        }
        report.setSpecialization(specialization);
        report.audit("classification role=" + role + " domain=" + domain);
    }

    private void estimateSeniority(ProfileSnapshot profile, CandidateIntelligenceReport report) {
        SeniorityBand band = mapSeniority(profile.seniority());
        int years = profile.yearsExperience() == null ? 0 : profile.yearsExperience();
        int expCount = profile.experiences() == null ? 0 : profile.experiences().size();
        if (years >= 12 || band == SeniorityBand.PRINCIPAL || band == SeniorityBand.EXECUTIVE) {
            band = years >= 15 ? SeniorityBand.EXECUTIVE : SeniorityBand.PRINCIPAL;
        } else if (years >= 8 || band == SeniorityBand.LEAD) {
            band = SeniorityBand.LEAD;
        } else if (years >= 5 || band == SeniorityBand.SENIOR) {
            band = SeniorityBand.SENIOR;
        } else if (years >= 2 || expCount >= 2) {
            band = SeniorityBand.MID;
        } else if (years >= 1) {
            band = SeniorityBand.JUNIOR;
        } else if (years == 0 && expCount == 0) {
            band = SeniorityBand.INTERN;
        }
        report.setSeniority(band);
        report.audit("seniority=" + band + " years=" + years);
    }

    private void detectMissingSkills(CandidateIntelligenceReport report) {
        List<String> expected = SkillTaxonomyCatalog.ROLE_EXPECTED_SKILLS.getOrDefault(
                report.getPrimaryRole().name(), List.of());
        Set<String> have = new LinkedHashSet<>(report.getNormalizedSkills());
        for (String e : expected) {
            if (!have.contains(e)) {
                report.getMissingSkills().add(e);
            }
        }
        report.audit("missingSkills=" + report.getMissingSkills().size());
    }

    private void buildTimeline(ProfileSnapshot profile, CandidateIntelligenceReport report) {
        List<ExperienceSnapshot> exps =
                profile.experiences() == null ? List.of() : new ArrayList<>(profile.experiences());
        exps.sort(Comparator.comparing((ExperienceSnapshot e) -> e.startDate() == null ? java.time.LocalDate.MIN : e.startDate())
                .reversed());
        for (ExperienceSnapshot e : exps) {
            String period = (e.startDate() == null ? "?" : e.startDate().toString())
                    + " - "
                    + (e.current() ? "Present" : (e.endDate() == null ? "?" : e.endDate().toString()));
            report.getCareerTimeline()
                    .add(new TimelineEntry(e.title(), e.company(), period, e.description()));
        }
        if (profile.educations() != null) {
            for (var ed : profile.educations()) {
                String period = (ed.startDate() == null ? "" : ed.startDate().toString())
                        + (ed.endDate() == null ? "" : " - " + ed.endDate());
                report.getCareerTimeline()
                        .add(new TimelineEntry(
                                ed.degree() == null ? "Education" : ed.degree(),
                                ed.institution(),
                                period,
                                ed.fieldOfStudy()));
            }
        }
        report.audit("timeline.entries=" + report.getCareerTimeline().size());
    }

    private void score(ProfileSnapshot profile, CandidateIntelligenceReport report) {
        double completeness = 0;
        if (profile.displayName() != null && !profile.displayName().isBlank()) {
            completeness += 0.1;
        }
        if (profile.summary() != null && profile.summary().length() > 40) {
            completeness += 0.15;
        }
        if (profile.email() != null) {
            completeness += 0.1;
        }
        if (profile.skills() != null && !profile.skills().isEmpty()) {
            completeness += 0.15;
        }
        if (profile.experiences() != null && !profile.experiences().isEmpty()) {
            completeness += 0.2;
        }
        if (profile.educations() != null && !profile.educations().isEmpty()) {
            completeness += 0.1;
        }
        if (profile.projects() != null && !profile.projects().isEmpty()) {
            completeness += 0.1;
        }
        if (profile.socialLinkCount() > 0) {
            completeness += 0.1;
        }
        report.setResumeCompletenessScore(clamp(completeness));

        double quality = report.getResumeCompletenessScore() * 0.6
                + Math.min(1.0, report.getNormalizedSkills().size() / 12.0) * 0.2
                + Math.min(1.0, report.getCareerTimeline().size() / 5.0) * 0.2;
        report.setProfileQualityScore(clamp(quality));

        double strength = report.getProfileQualityScore() * 0.5
                + seniorityWeight(report.getSeniority()) * 0.3
                + Math.min(1.0, (report.getNormalizedSkills().size() - report.getMissingSkills().size()) / 10.0)
                        * 0.2;
        report.setCareerStrengthScore(clamp(strength));
        report.audit("scores completeness="
                + report.getResumeCompletenessScore()
                + " quality="
                + report.getProfileQualityScore()
                + " strength="
                + report.getCareerStrengthScore());
    }

    private void weaknessesAndRecommendations(CandidateIntelligenceReport report) {
        if (report.getMissingSkills().isEmpty() && report.getResumeCompletenessScore() < 0.7) {
            report.getWeaknesses().add("Profile sections are incomplete");
        }
        for (String m : report.getMissingSkills()) {
            report.getWeaknesses().add("Missing expected skill for role: " + m);
            report.getRecommendedLearning().add("Learn " + m);
        }
        if (report.getTechnicalStackGroups().getOrDefault("cloud", List.of()).isEmpty()
                && report.getPrimaryDomain() == CareerDomain.SOFTWARE_ENGINEERING) {
            report.getWeaknesses().add("Limited cloud / platform tooling evidence");
            report.getRecommendedLearning().add("Build cloud deployment experience (Docker/Kubernetes/AWS)");
        }
        if (report.getCareerTimeline().isEmpty()) {
            report.getWeaknesses().add("No career timeline entries");
        }

        Set<String> keywords = new LinkedHashSet<>(report.getNormalizedSkills());
        keywords.add(report.getPrimaryRole().name().toLowerCase(Locale.ROOT).replace('_', ' '));
        keywords.add(report.getSeniority().name().toLowerCase(Locale.ROOT));
        keywords.addAll(report.getMissingSkills());
        report.getAtsKeywords().addAll(keywords.stream().limit(40).toList());
        report.audit("weaknesses=" + report.getWeaknesses().size() + " learning=" + report.getRecommendedLearning().size());
    }

    private String buildDeterministicSummary(ProfileSnapshot profile, CandidateIntelligenceReport report) {
        return String.format(
                Locale.ROOT,
                "%s is a %s %s specializing in %s with %d normalized skills and a career strength score of %.0f%%.",
                profile.displayName() == null ? "Candidate" : profile.displayName(),
                report.getSeniority().name().toLowerCase(Locale.ROOT),
                report.getPrimaryRole().name().toLowerCase(Locale.ROOT).replace('_', ' '),
                report.getSpecialization(),
                report.getNormalizedSkills().size(),
                report.getCareerStrengthScore() * 100);
    }

    private static SeniorityBand mapSeniority(String level) {
        if (level == null || level.isBlank()) {
            return SeniorityBand.MID;
        }
        return switch (level.trim().toUpperCase(Locale.ROOT)) {
            case "INTERN" -> SeniorityBand.INTERN;
            case "JUNIOR" -> SeniorityBand.JUNIOR;
            case "MID" -> SeniorityBand.MID;
            case "SENIOR" -> SeniorityBand.SENIOR;
            case "LEAD" -> SeniorityBand.LEAD;
            case "PRINCIPAL" -> SeniorityBand.PRINCIPAL;
            case "EXECUTIVE" -> SeniorityBand.EXECUTIVE;
            default -> SeniorityBand.MID;
        };
    }

    private static double seniorityWeight(SeniorityBand band) {
        return switch (band) {
            case INTERN -> 0.2;
            case JUNIOR -> 0.35;
            case MID -> 0.55;
            case SENIOR -> 0.7;
            case LEAD -> 0.8;
            case PRINCIPAL -> 0.9;
            case EXECUTIVE -> 0.95;
        };
    }

    private static List<String> intersect(List<String> skills, Set<String> set) {
        return skills.stream().filter(set::contains).collect(Collectors.toCollection(ArrayList::new));
    }

    private static boolean containsAny(String text, String... needles) {
        for (String n : needles) {
            if (text.contains(n)) {
                return true;
            }
        }
        return false;
    }

    private static String safe(String s) {
        return s == null ? "" : s;
    }

    private static double clamp(double v) {
        return Math.max(0, Math.min(1, v));
    }
}
