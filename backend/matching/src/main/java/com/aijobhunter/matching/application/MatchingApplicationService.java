package com.aijobhunter.matching.application;

import com.aijobhunter.common.error.ApiException;
import com.aijobhunter.common.port.JobQueryPort;
import com.aijobhunter.common.port.JobQueryPort.JobSnapshot;
import com.aijobhunter.common.port.MatchExplanationPort;
import com.aijobhunter.common.port.ProfileQueryPort;
import com.aijobhunter.common.port.ProfileQueryPort.ProfileSnapshot;
import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.matching.domain.JobMatch;
import com.aijobhunter.matching.domain.MatchScoreBreakdown;
import com.aijobhunter.matching.domain.MatchScorer;
import com.aijobhunter.matching.domain.MatchStatus;
import com.aijobhunter.matching.domain.port.in.MatchingCommands.MatchView;
import com.aijobhunter.matching.domain.port.in.MatchingCommands.RunCommand;
import com.aijobhunter.matching.domain.port.in.MatchingCommands.RunResult;
import com.aijobhunter.matching.domain.port.in.MatchingCommands.UpdateStatusCommand;
import com.aijobhunter.matching.domain.port.in.MatchingUseCases;
import com.aijobhunter.matching.domain.port.out.JobMatchRepositoryPort;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Matching application service — implements the inbound port, depends only on outbound ports + domain services.
 */
@Service
public class MatchingApplicationService implements MatchingUseCases {

    private final JobMatchRepositoryPort matchRepository;
    private final MatchScorer scorer;
    private final ProfileQueryPort profileQueryPort;
    private final JobQueryPort jobQueryPort;
    private final MatchExplanationPort matchExplanationPort;
    private final boolean llmExplanationsEnabled;

    public MatchingApplicationService(
            JobMatchRepositoryPort matchRepository,
            MatchScorer scorer,
            ProfileQueryPort profileQueryPort,
            JobQueryPort jobQueryPort,
            MatchExplanationPort matchExplanationPort,
            @Value("${app.matching.llm-explanations-enabled:false}") boolean llmExplanationsEnabled) {
        this.matchRepository = matchRepository;
        this.scorer = scorer;
        this.profileQueryPort = profileQueryPort;
        this.jobQueryPort = jobQueryPort;
        this.matchExplanationPort = matchExplanationPort;
        this.llmExplanationsEnabled = llmExplanationsEnabled;
    }

    @Override
    @Transactional
    public RunResult run(UserPrincipal principal, RunCommand command) {
        ProfileSnapshot profile = profileQueryPort.requireMine(principal.getTenantId(), principal.getUserId());
        List<JobSnapshot> jobs = jobQueryPort.listActive(principal.getTenantId());
        if (jobs.isEmpty()) {
            return new RunResult(0, List.of());
        }

        matchRepository.deleteAllForProfile(principal.getTenantId(), profile.id());

        double minScore = command == null || command.minScore() == null ? 0.0 : command.minScore();
        boolean withLlm = llmExplanationsEnabled
                && command != null
                && Boolean.TRUE.equals(command.includeLlmExplanation());

        List<JobMatch> created = new ArrayList<>();
        int llmUsed = 0;
        for (JobSnapshot job : jobs) {
            MatchScoreBreakdown breakdown = scorer.score(profile, job);
            if (breakdown.total() < minScore) {
                continue;
            }
            String explanation = breakdown.toReadable();
            // Cap expensive LLM explanations (same bound as Gen-2 explain-top-k default)
            if (withLlm && breakdown.total() >= 50.0 && llmUsed < 5) {
                try {
                    explanation = matchExplanationPort.explainMatch(
                            principal.getTenantId(),
                            profile.toContextText(),
                            job.toMatchText(),
                            breakdown.total());
                    llmUsed++;
                } catch (Exception ignored) {
                    // keep deterministic breakdown when LLM unavailable
                }
            }
            JobMatch match = new JobMatch(
                    UUID.randomUUID(),
                    principal.getTenantId(),
                    profile.id(),
                    job.id(),
                    breakdown.total(),
                    explanation,
                    breakdown.toReadable());
            created.add(match);
        }

        if (created.isEmpty()) {
            return new RunResult(0, List.of());
        }
        created = new ArrayList<>(matchRepository.saveAll(created));
        created.sort(Comparator.comparingDouble(JobMatch::getScore).reversed());
        Map<UUID, JobSnapshot> jobsById =
                jobs.stream().collect(Collectors.toMap(JobSnapshot::id, j -> j, (a, b) -> a));
        List<MatchView> views = created.stream()
                .map(m -> {
                    JobSnapshot job = jobsById.get(m.getJobId());
                    return job == null ? toViewWithoutJob(m) : toView(m, job);
                })
                .toList();
        return new RunResult(views.size(), views);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MatchView> list(UserPrincipal principal) {
        ProfileSnapshot profile = profileQueryPort.requireMine(principal.getTenantId(), principal.getUserId());
        List<JobMatch> matches = matchRepository.findByProfile(principal.getTenantId(), profile.id());
        Map<UUID, JobSnapshot> jobsById = jobQueryPort.findByIds(
                principal.getTenantId(),
                matches.stream().map(JobMatch::getJobId).distinct().toList());
        return matches.stream()
                .map(m -> {
                    JobSnapshot job = jobsById.get(m.getJobId());
                    return job == null ? toViewWithoutJob(m) : toView(m, job);
                })
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MatchView get(UserPrincipal principal, UUID matchId) {
        JobMatch match = matchRepository
                .findById(principal.getTenantId(), matchId)
                .orElseThrow(() -> ApiException.notFound("Match not found"));
        return toView(match, jobQueryPort.require(principal.getTenantId(), match.getJobId()));
    }

    @Override
    @Transactional
    public MatchView updateStatus(UserPrincipal principal, UUID matchId, UpdateStatusCommand command) {
        JobMatch match = matchRepository
                .findById(principal.getTenantId(), matchId)
                .orElseThrow(() -> ApiException.notFound("Match not found"));
        MatchStatus status;
        try {
            status = MatchStatus.valueOf(command.status().trim().toUpperCase());
        } catch (Exception ex) {
            throw ApiException.badRequest("Invalid status. Use NEW, VIEWED, DISMISSED, SAVED");
        }
        match.setStatus(status);
        matchRepository.save(match);
        return toView(match, jobQueryPort.require(principal.getTenantId(), match.getJobId()));
    }

    private static MatchView toView(JobMatch match, JobSnapshot job) {
        return new MatchView(
                match.getId(),
                match.getProfileId(),
                match.getJobId(),
                match.getScore(),
                match.getExplanation(),
                match.getScoreBreakdown(),
                match.getStatus(),
                job.title(),
                job.company(),
                job.location(),
                job.remoteAllowed());
    }

    private static MatchView toViewWithoutJob(JobMatch match) {
        return new MatchView(
                match.getId(),
                match.getProfileId(),
                match.getJobId(),
                match.getScore(),
                match.getExplanation(),
                match.getScoreBreakdown(),
                match.getStatus(),
                null,
                null,
                null,
                null);
    }
}
