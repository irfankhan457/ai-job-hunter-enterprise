package com.aijobhunter.jobintelligence.application.service;

import com.aijobhunter.common.error.ApiException;
import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.jobintelligence.application.dto.JobIntelligenceDtos.CreateJobRequest;
import com.aijobhunter.jobintelligence.application.dto.JobIntelligenceDtos.JobResponse;
import com.aijobhunter.jobintelligence.application.dto.JobIntelligenceDtos.MatchBatchResponse;
import com.aijobhunter.jobintelligence.application.dto.JobIntelligenceDtos.MatchResponse;
import com.aijobhunter.jobintelligence.application.mapper.JobIntelligenceMapper;
import com.aijobhunter.jobintelligence.application.pipeline.JobMatchEngine;
import com.aijobhunter.jobintelligence.application.pipeline.JobNormalizationEngine;
import com.aijobhunter.jobintelligence.application.port.JobIntelligenceAIPort;
import com.aijobhunter.jobintelligence.application.port.JobRepositoryPort;
import com.aijobhunter.jobintelligence.application.port.ProfileQueryPort;
import com.aijobhunter.jobintelligence.domain.model.JobAiAuditEntry;
import com.aijobhunter.jobintelligence.domain.model.JobMatch;
import com.aijobhunter.jobintelligence.domain.model.JobPosting;
import com.aijobhunter.jobintelligence.domain.model.NormalizedJob;
import com.aijobhunter.jobintelligence.application.port.ProfileSnapshot;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class JobIntelligenceApplicationService {

    /** Cap expensive AI explanations to the highest-priority matches (deterministic scores still for all). */
    private final int aiExplainTopK;

    private final JobNormalizationEngine normalizationEngine;
    private final JobMatchEngine matchEngine;
    private final JobRepositoryPort repository;
    private final ProfileQueryPort profileQueryPort;
    private final JobIntelligenceAIPort aiPort;
    private final JobIntelligenceMapper mapper;

    public JobIntelligenceApplicationService(
            JobNormalizationEngine normalizationEngine,
            JobMatchEngine matchEngine,
            JobRepositoryPort repository,
            ProfileQueryPort profileQueryPort,
            JobIntelligenceAIPort aiPort,
            JobIntelligenceMapper mapper,
            @Value("${app.job-intelligence.ai.explain-top-k:5}") int aiExplainTopK) {
        this.normalizationEngine = normalizationEngine;
        this.matchEngine = matchEngine;
        this.repository = repository;
        this.profileQueryPort = profileQueryPort;
        this.aiPort = aiPort;
        this.mapper = mapper;
        this.aiExplainTopK = Math.max(0, aiExplainTopK);
    }

    @Transactional
    public JobResponse createJob(UserPrincipal principal, CreateJobRequest request) {
        NormalizedJob normalized = normalizationEngine.normalize(
                request.title(), request.company(), request.location(), request.description());

        // duplicate detection by content hash
        var existing = repository.findByContentHash(principal.getTenantId(), normalized.getContentHash());
        if (existing.isPresent()) {
            JobPosting dup = existing.get();
            JobResponse response = mapper.toJobResponse(dup);
            // re-wrap as duplicate marker for client clarity
            return new JobResponse(
                    response.id(),
                    response.title(),
                    response.company(),
                    response.location(),
                    response.description(),
                    response.applyUrl(),
                    response.externalId(),
                    response.normalizedTitle(),
                    response.skills(),
                    response.salaryMin(),
                    response.salaryMax(),
                    response.salaryCurrency(),
                    response.experienceYearsMin(),
                    response.experienceYearsMax(),
                    response.remoteAllowed(),
                    response.visaSponsorship(),
                    response.seniority(),
                    response.jobFamily(),
                    response.classificationNotes(),
                    response.contentHash(),
                    dup.getId(),
                    true,
                    response.aiProvider(),
                    response.promptName(),
                    response.promptVersion(),
                    response.createdAt());
        }

        var classification = aiPort.classify(normalized);
        normalized.setClassificationNotes(
                (normalized.getClassificationNotes() == null ? "" : normalized.getClassificationNotes() + "; ")
                        + classification.notes());

        JobPosting job = new JobPosting(UUID.randomUUID(), principal.getTenantId(), principal.getUserId());
        job.setApplyUrl(request.applyUrl());
        job.setExternalId(request.externalId());
        job.applyNormalized(
                normalized, mapper.toJson(new ArrayList<>(normalized.getSkills())), classification.notes());
        job.setAiProvider(classification.providerId());
        job.setPromptName(classification.promptName());
        job.setPromptVersion(classification.promptVersion());

        JobPosting saved = repository.saveJob(job);
        repository.saveAudit(new JobAiAuditEntry(
                UUID.randomUUID(),
                principal.getTenantId(),
                saved.getId(),
                null,
                "job.classify",
                classification.providerId(),
                classification.promptName(),
                classification.promptVersion(),
                classification.requestId(),
                classification.tokensUsed(),
                classification.auditDetail()));
        return mapper.toJobResponse(saved);
    }

    @Transactional
    public MatchBatchResponse matchProfile(UserPrincipal principal, UUID profileId) {
        ProfileSnapshot profile = profileQueryPort.getProfile(principal, profileId);
        List<JobPosting> jobs = repository.listActiveJobs(principal.getTenantId());
        if (jobs.isEmpty()) {
            return new MatchBatchResponse(profileId, 0, List.of());
        }

        repository.deleteMatchesForProfile(principal.getTenantId(), profileId);

        String profileSummary = profile.displayName()
                + " | "
                + profile.headline()
                + " | skills="
                + (profile.skillNames() == null ? "" : profile.skillNames());

        // Phase 1: deterministic scoring only (no AI) — O(n) CPU, no network
        List<Scored> scored = new ArrayList<>();
        for (JobPosting job : jobs) {
            if (job.getDuplicateOfJobId() != null) {
                continue; // skip duplicate shells
            }
            Set<String> jobSkills = new HashSet<>(mapper.readList(job.getSkillsJson()));
            var result = matchEngine.match(profile, job, jobSkills);

            JobMatch match = new JobMatch(
                    UUID.randomUUID(),
                    principal.getTenantId(),
                    profileId,
                    job.getId(),
                    result.matchScore(),
                    result.priorityScore(),
                    result.interviewProbability(),
                    0);
            match.setMissingSkillsJson(mapper.toJson(result.missingSkills()));
            match.setRecommendedLearningJson(mapper.toJson(result.recommendedLearning()));
            match.setExplanation(result.explanation());
            match.setBreakdownJson(mapper.toJson(result.breakdown()));
            match.setPromptName("job.intelligence.explain_match");
            match.setPromptVersion("1.0.0");
            match.setAiProvider("none");
            scored.add(new Scored(match, job, result.priorityScore(), result.explanation(), jobSkills));
        }

        scored.sort(Comparator.comparingDouble(Scored::priority).reversed());

        // Phase 2: AI explanations only for top-K (safe latency bound)
        int explainLimit = Math.min(aiExplainTopK, scored.size());
        for (int i = 0; i < explainLimit; i++) {
            Scored s = scored.get(i);
            String jobSummary =
                    s.job().getTitle() + " @ " + s.job().getCompany() + " skills=" + s.jobSkills();
            String aiExplain =
                    aiPort.explainMatch(profileSummary, jobSummary, s.deterministicExplanation()).orElse(null);
            if (aiExplain != null && !aiExplain.isBlank()) {
                s.match().setExplanationAi(aiExplain);
                s.match().setAiProvider("ai-platform");
            }
        }

        List<JobMatch> toSave = new ArrayList<>(scored.size());
        int rank = 1;
        for (Scored s : scored) {
            s.match().setRankPosition(rank++);
            toSave.add(s.match());
        }
        List<JobMatch> savedMatches = repository.saveMatches(toSave);

        List<MatchResponse> responses = new ArrayList<>(savedMatches.size());
        for (int i = 0; i < savedMatches.size(); i++) {
            responses.add(mapper.toMatchResponse(savedMatches.get(i), scored.get(i).job()));
        }

        repository.saveAudit(new JobAiAuditEntry(
                UUID.randomUUID(),
                principal.getTenantId(),
                null,
                null,
                "job.match.batch",
                "ai-platform",
                "job.intelligence.explain_match",
                "1.0.0",
                null,
                null,
                "matched jobs="
                        + responses.size()
                        + " aiExplainTopK="
                        + explainLimit
                        + " profile="
                        + profileId));

        return new MatchBatchResponse(profileId, jobs.size(), responses);
    }

    @Transactional(readOnly = true)
    public List<MatchResponse> listMatches(UserPrincipal principal, UUID profileId) {
        // access check via profile ownership
        profileQueryPort.getProfile(principal, profileId);
        List<JobMatch> matches = repository.listMatches(principal.getTenantId(), profileId);
        if (matches.isEmpty()) {
            return List.of();
        }
        List<UUID> jobIds = matches.stream().map(JobMatch::getJobId).distinct().toList();
        Map<UUID, JobPosting> jobsById = repository.findJobsByIds(principal.getTenantId(), jobIds);
        List<MatchResponse> out = new ArrayList<>(matches.size());
        for (JobMatch m : matches) {
            out.add(mapper.toMatchResponse(m, jobsById.get(m.getJobId())));
        }
        return out;
    }

    private record Scored(
            JobMatch match,
            JobPosting job,
            double priority,
            String deterministicExplanation,
            Set<String> jobSkills) {
    }
}
