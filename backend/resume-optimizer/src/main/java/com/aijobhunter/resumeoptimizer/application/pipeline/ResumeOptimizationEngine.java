package com.aijobhunter.resumeoptimizer.application.pipeline;

import com.aijobhunter.resumeoptimizer.application.port.JobSnapshot;
import com.aijobhunter.resumeoptimizer.application.port.ProfileSnapshot;
import com.aijobhunter.resumeoptimizer.application.port.ProfileSnapshot.ExperienceSnapshot;
import com.aijobhunter.resumeoptimizer.application.port.ProfileSnapshot.ProjectSnapshot;
import com.aijobhunter.resumeoptimizer.application.port.ProfileSnapshot.SkillSnapshot;
import com.aijobhunter.resumeoptimizer.application.pipeline.ResumeScoreEngine.ScoreResult;
import com.aijobhunter.resumeoptimizer.domain.model.ChangeReport;
import com.aijobhunter.resumeoptimizer.domain.model.ExportFormat;
import com.aijobhunter.resumeoptimizer.domain.model.OptimizationStatus;
import com.aijobhunter.resumeoptimizer.domain.model.OptimizedResume;
import com.aijobhunter.resumeoptimizer.domain.model.ResumeOptimizationReport;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.stereotype.Component;

/**
 * Deterministic job-specific resume optimization pipeline (AI enriches separately).
 * Never mutates the original Profile Intelligence record.
 */
@Component
public class ResumeOptimizationEngine {

    private final ResumeScoreEngine scoreEngine;

    public ResumeOptimizationEngine(ResumeScoreEngine scoreEngine) {
        this.scoreEngine = scoreEngine;
    }

    public ResumeOptimizationReport optimize(ProfileSnapshot profile, JobSnapshot job, ExportFormat exportFormat) {
        ResumeOptimizationReport report = new ResumeOptimizationReport();
        report.setProfileId(profile.id());
        report.setJobId(job.id());
        report.setStatus(OptimizationStatus.SUCCEEDED);
        report.setExportFormat(exportFormat == null ? ExportFormat.MARKDOWN : exportFormat);
        report.audit("pipeline.start profileId=" + profile.id() + " jobId=" + job.id());

        Set<String> jobKeywords = extractJobKeywords(job);
        report.audit("ats.keywords.extracted count=" + jobKeywords.size());

        OptimizedResume original = snapshotFromProfile(profile);
        report.setOriginalSnapshot(original);

        ScoreResult before = scoreEngine.score(original, jobKeywords);
        report.setScoreBefore(before.overallScore());
        report.setKeywordCoverageBefore(before.keywordCoverage());
        report.getMissingKeywords().addAll(before.missingKeywords());
        report.audit("score.before overall=" + before.overallScore() + " coverage=" + before.keywordCoverage());

        OptimizedResume optimized = deepCopy(original);
        ChangeReport changes = new ChangeReport();

        optimizeSkills(optimized, jobKeywords, before.missingKeywords(), changes, report);
        optimizeSummary(optimized, job, jobKeywords, changes, report);
        enhanceExperienceBullets(optimized, jobKeywords, changes, report);
        improveAchievements(optimized, changes, report);
        injectAtsKeywords(optimized, jobKeywords, changes, report);
        jobSpecificHeadline(optimized, job, changes, report);

        ScoreResult after = scoreEngine.score(optimized, jobKeywords);
        report.setScoreAfter(after.overallScore());
        report.setKeywordCoverageAfter(after.keywordCoverage());
        report.setOptimizedResume(optimized);
        report.setChangeReport(changes);

        buildRecommendations(report, after.missingKeywords(), job);
        report.setExplanation(buildDeterministicExplanation(report, job));
        report.audit("pipeline.complete delta=" + report.scoreDelta() + " changes=" + changes.size());
        return report;
    }

    private Set<String> extractJobKeywords(JobSnapshot job) {
        Set<String> keys = new LinkedHashSet<>();
        keys.addAll(AtsKeywordCatalog.extractKeywords(job.title()));
        keys.addAll(AtsKeywordCatalog.extractKeywords(job.description()));
        keys.addAll(AtsKeywordCatalog.extractKeywords(job.normalizedTitle()));
        if (job.skills() != null) {
            for (String s : job.skills()) {
                String n = AtsKeywordCatalog.normalize(s);
                if (!n.isBlank()) {
                    keys.add(n);
                }
            }
        }
        return keys;
    }

    private OptimizedResume snapshotFromProfile(ProfileSnapshot profile) {
        OptimizedResume r = new OptimizedResume();
        r.setDisplayName(profile.displayName());
        r.setHeadline(profile.headline());
        r.setSummary(profile.summary());
        r.setEmail(profile.email());
        r.setPhone(profile.phone());
        r.setLocation(profile.location());
        if (profile.skills() != null) {
            for (SkillSnapshot s : profile.skills()) {
                if (s.name() != null && !s.name().isBlank()) {
                    r.getSkills().add(s.name().trim());
                }
            }
        }
        if (profile.experiences() != null) {
            for (ExperienceSnapshot e : profile.experiences()) {
                r.getExperiences().add(new OptimizedResume.ExperienceBullet(e.title(), e.company(), e.description() == null ? "" : e.description()));
            }
        }
        if (profile.projects() != null) {
            for (var p : profile.projects()) {
                if (p.description() != null && !p.description().isBlank()) {
                    r.getAchievements().add(p.name() + ": " + p.description());
                } else if (p.name() != null) {
                    r.getAchievements().add("Delivered project " + p.name());
                }
            }
        }
        return r;
    }

    private void optimizeSkills(
            OptimizedResume resume,
            Set<String> jobKeywords,
            Set<String> missing,
            ChangeReport changes,
            ResumeOptimizationReport report) {
        LinkedHashSet<String> ordered = new LinkedHashSet<>();
        // job-relevant first
        for (String kw : jobKeywords) {
            for (String existing : new ArrayList<>(resume.getSkills())) {
                if (AtsKeywordCatalog.normalize(existing).equals(kw)
                        || existing.toLowerCase(Locale.ROOT).contains(kw)) {
                    ordered.add(existing);
                }
            }
        }
        for (String existing : resume.getSkills()) {
            ordered.add(existing);
        }
        List<String> inserted = new ArrayList<>();
        for (String m : missing) {
            String display = titleCase(m);
            if (ordered.stream().noneMatch(s -> AtsKeywordCatalog.normalize(s).equals(m))) {
                ordered.add(display);
                inserted.add(display);
            }
        }
        String before = String.join(", ", resume.getSkills());
        resume.getSkills().clear();
        resume.getSkills().addAll(ordered);
        String after = String.join(", ", resume.getSkills());
        if (!before.equals(after)) {
            changes.add(
                    "skills",
                    inserted.isEmpty() ? "REORDER" : "INSERT_KEYWORDS",
                    before,
                    after,
                    inserted.isEmpty()
                            ? "Prioritize job-relevant skills for ATS scanners"
                            : "Insert missing ATS keywords as skill suggestions: " + inserted);
            report.audit("skills.optimized inserted=" + inserted.size());
        }
    }

    private void optimizeSummary(OptimizedResume resume, JobSnapshot job,
            Set<String> jobKeywords,
            ChangeReport changes,
            ResumeOptimizationReport report) {
        String before = resume.getSummary() == null ? "" : resume.getSummary();
        StringBuilder sb = new StringBuilder();
        if (!before.isBlank()) {
            sb.append(before.trim());
            if (!before.trim().endsWith(".")) {
                sb.append('.');
            }
            sb.append(' ');
        } else {
            sb.append("Results-driven professional targeting ")
                    .append(job.title() == null ? "this role" : job.title())
                    .append(". ");
        }
        List<String> top = jobKeywords.stream().limit(5).toList();
        if (!top.isEmpty()) {
            String tail = "Aligned with " + job.title() + " requirements including "
                    + String.join(", ", top) + ".";
            if (!before.toLowerCase(Locale.ROOT).contains(top.getFirst())) {
                sb.append(tail);
            }
        }
        String after = sb.toString().trim();
        if (!after.equals(before)) {
            resume.setSummary(after);
            changes.add(
                    "summary",
                    "ENHANCE",
                    before,
                    after,
                    "Job-specific summary optimization with ATS keyword alignment");
            report.audit("summary.optimized");
        }
    }

    private void enhanceExperienceBullets(
            OptimizedResume resume, Set<String> jobKeywords, ChangeReport changes, ResumeOptimizationReport report) {
        List<OptimizedResume.ExperienceBullet> enhanced = new ArrayList<>();
        for (OptimizedResume.ExperienceBullet exp : resume.getExperiences()) {
            String before = exp.enhancedBullets() == null ? "" : exp.enhancedBullets();
            String after = enhanceBullet(before, exp.title(), jobKeywords);
            if (!after.equals(before)) {
                changes.add(
                        "experience",
                        "ENHANCE_BULLET",
                        before,
                        after,
                        "Strengthen achievement wording and weave job keywords for " + exp.title());
            }
            enhanced.add(new OptimizedResume.ExperienceBullet(exp.title(), exp.company(), after));
        }
        resume.getExperiences().clear();
        resume.getExperiences().addAll(enhanced);
        report.audit("experience.enhanced count=" + enhanced.size());
    }

    private String enhanceBullet(String original, String title, Set<String> jobKeywords) {
        String base = original == null || original.isBlank()
                ? "Contributed to " + (title == null ? "key initiatives" : title) + " deliverables"
                : original.trim();
        String lower = base.toLowerCase(Locale.ROOT);
        if (!lower.startsWith("led ")
                && !lower.startsWith("built ")
                && !lower.startsWith("delivered ")
                && !lower.startsWith("designed ")
                && !lower.startsWith("implemented ")
                && !lower.startsWith("improved ")
                && !lower.startsWith("owned ")) {
            base = "Delivered " + Character.toLowerCase(base.charAt(0)) + base.substring(1);
        }
        if (!base.matches("(?s).*\\d+%.*") && !base.toLowerCase(Locale.ROOT).contains("impact")) {
            base = base.endsWith(".") ? base.substring(0, base.length() - 1) : base;
            base = base + ", driving measurable impact across delivery metrics.";
        }
        for (String kw : jobKeywords) {
            if (!base.toLowerCase(Locale.ROOT).contains(kw)) {
                // lightly append one high-value keyword context once
                base = base.endsWith(".") ? base.substring(0, base.length() - 1) : base;
                base = base + " (stack: " + kw + ").";
                break;
            }
        }
        return base;
    }

    private void improveAchievements(OptimizedResume resume, ChangeReport changes, ResumeOptimizationReport report) {
        List<String> improved = new ArrayList<>();
        for (String a : resume.getAchievements()) {
            String before = a == null ? "" : a;
            String after = before;
            if (!before.isBlank() && !before.toLowerCase(Locale.ROOT).matches(".*(increased|reduced|improved|delivered|led).*")) {
                after = "Delivered " + Character.toLowerCase(before.charAt(0)) + before.substring(1);
                if (!after.endsWith(".")) {
                    after = after + ".";
                }
                changes.add("achievements", "REWORD", before, after, "Achievement wording improvement for impact");
            }
            improved.add(after);
        }
        resume.getAchievements().clear();
        resume.getAchievements().addAll(improved);
        report.audit("achievements.improved count=" + improved.size());
    }

    private void injectAtsKeywords(
            OptimizedResume resume, Set<String> jobKeywords, ChangeReport changes, ResumeOptimizationReport report) {
        String before = String.join(", ", resume.getAtsKeywords());
        LinkedHashSet<String> ats = new LinkedHashSet<>(resume.getAtsKeywords());
        for (String kw : jobKeywords) {
            ats.add(kw);
        }
        for (String skill : resume.getSkills()) {
            String n = AtsKeywordCatalog.normalize(skill);
            if (!n.isBlank()) {
                ats.add(n);
            }
        }
        resume.getAtsKeywords().clear();
        resume.getAtsKeywords().addAll(ats);
        String after = String.join(", ", resume.getAtsKeywords());
        if (!before.equals(after)) {
            changes.add("ats_keywords", "OPTIMIZE", before, after, "ATS keyword section optimization for job match");
            report.audit("ats.keywords.section count=" + ats.size());
        }
    }

    private void jobSpecificHeadline(OptimizedResume resume, JobSnapshot job, ChangeReport changes, ResumeOptimizationReport report) {
        String before = resume.getHeadline() == null ? "" : resume.getHeadline();
        if (job.title() == null || job.title().isBlank()) {
            return;
        }
        String after = before;
        if (before.isBlank()) {
            after = job.title();
        } else if (!before.toLowerCase(Locale.ROOT).contains(job.title().toLowerCase(Locale.ROOT).split("\\s+")[0])) {
            after = before + " | Targeting " + job.title();
        }
        if (!after.equals(before)) {
            resume.setHeadline(after);
            changes.add("headline", "JOB_ALIGN", before, after, "Align headline with target job title");
            report.audit("headline.optimized");
        }
    }

    private void buildRecommendations(ResumeOptimizationReport report, Set<String> stillMissing, JobSnapshot job) {
        if (!stillMissing.isEmpty()) {
            report.getRecommendations()
                    .add("Consider gaining hands-on evidence for remaining keywords: " + stillMissing);
        }
        if (report.getScoreAfter() < 0.7) {
            report.getRecommendations()
                    .add("Add quantified metrics (%, $, latency, users) to experience bullets for stronger ATS + human scoring.");
        }
        if (report.getOriginalSnapshot() != null
                && (report.getOriginalSnapshot().getSummary() == null
                        || report.getOriginalSnapshot().getSummary().length() < 80)) {
            report.getRecommendations().add("Expand professional summary to 3–5 sentences tailored to " + job.title() + ".");
        }
        report.getRecommendations()
                .add("Keep the original profile unchanged; apply optimized content only when exporting or submitting.");
        report.getRecommendations()
                .add("Review change report and accept only truthful keyword insertions you can defend in interview.");
    }

    private String buildDeterministicExplanation(ResumeOptimizationReport report, JobSnapshot job) {
        return "Optimized resume snapshot for job '"
                + job.title()
                + "' at "
                + job.company()
                + ". Score improved from "
                + report.getScoreBefore()
                + " to "
                + report.getScoreAfter()
                + " (delta "
                + String.format(Locale.ROOT, "%.3f", report.scoreDelta())
                + "). Keyword coverage "
                + report.getKeywordCoverageBefore()
                + " → "
                + report.getKeywordCoverageAfter()
                + ". "
                + report.getChangeReport().size()
                + " explainable changes recorded. Original profile was not modified.";
    }

    private OptimizedResume deepCopy(OptimizedResume src) {
        OptimizedResume r = new OptimizedResume();
        r.setDisplayName(src.getDisplayName());
        r.setHeadline(src.getHeadline());
        r.setSummary(src.getSummary());
        r.setEmail(src.getEmail());
        r.setPhone(src.getPhone());
        r.setLocation(src.getLocation());
        r.getSkills().addAll(src.getSkills());
        for (var e : src.getExperiences()) {
            r.getExperiences().add(new OptimizedResume.ExperienceBullet(e.title(), e.company(), e.enhancedBullets()));
        }
        r.getAchievements().addAll(src.getAchievements());
        r.getAtsKeywords().addAll(src.getAtsKeywords());
        return r;
    }

    private static String titleCase(String s) {
        if (s == null || s.isBlank()) {
            return s;
        }
        if (s.equals("ci/cd") || s.equals("sql") || s.equals("rest")) {
            return s.toUpperCase(Locale.ROOT);
        }
        String[] parts = s.split(" ");
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            if (!sb.isEmpty()) {
                sb.append(' ');
            }
            if (p.length() <= 2) {
                sb.append(p.toUpperCase(Locale.ROOT));
            } else {
                sb.append(Character.toUpperCase(p.charAt(0))).append(p.substring(1));
            }
        }
        return sb.toString();
    }
}
