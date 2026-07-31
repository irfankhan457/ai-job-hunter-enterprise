package com.aijobhunter.interviewintelligence.application.service;

import com.aijobhunter.interviewintelligence.application.port.InterviewIntelligenceMetrics;
import com.aijobhunter.interviewintelligence.config.InterviewIntelligenceProperties;
import com.aijobhunter.interviewintelligence.domain.model.InterviewPrepWorkspace;
import com.aijobhunter.interviewintelligence.domain.model.LearningPlanItem;
import com.aijobhunter.interviewintelligence.domain.model.MockInterviewSession;
import com.aijobhunter.interviewintelligence.domain.model.MockSessionStatus;
import com.aijobhunter.interviewintelligence.domain.port.InterviewPrepRepositoryPort;
import com.aijobhunter.interviewintelligence.domain.port.MockInterviewRepositoryPort;
import com.aijobhunter.common.security.UserPrincipal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Background maintenance use-cases (invoked by schedulers). Reuses application services.
 */
@Service
public class InterviewIntelligenceMaintenanceService {

    private static final Logger log = LoggerFactory.getLogger(InterviewIntelligenceMaintenanceService.class);

    private final MockInterviewRepositoryPort mockRepository;
    private final InterviewPrepRepositoryPort prepRepository;
    private final LearningIntelligenceApplicationService learningService;
    private final InterviewIntelligenceProperties properties;
    private final InterviewIntelligenceMetrics metrics;

    public InterviewIntelligenceMaintenanceService(
            MockInterviewRepositoryPort mockRepository,
            InterviewPrepRepositoryPort prepRepository,
            LearningIntelligenceApplicationService learningService,
            InterviewIntelligenceProperties properties,
            InterviewIntelligenceMetrics metrics) {
        this.mockRepository = mockRepository;
        this.prepRepository = prepRepository;
        this.learningService = learningService;
        this.properties = properties;
        this.metrics = metrics;
    }

    /**
     * Expire open mock sessions that have been idle past the configured TTL.
     * Uses started_at when present, otherwise created_at.
     */
    @Transactional
    public int expireStaleMockSessions() {
        int hours = Math.max(1, properties.getJobs().getMockExpiryHours());
        int batch = Math.max(1, Math.min(500, properties.getJobs().getMockExpiryBatchSize()));
        Instant cutoff = Instant.now().minus(hours, ChronoUnit.HOURS);
        // Repository pre-filters open sessions older than cutoff (index-backed query).
        List<MockInterviewSession> candidates = mockRepository.findOpenSessionsForExpiry(cutoff, batch);
        int expired = 0;
        for (MockInterviewSession session : candidates) {
            try {
                if (!session.getStatus().isOpen()) {
                    continue;
                }
                session.expire();
                mockRepository.saveSession(session);
                expired++;
            } catch (RuntimeException e) {
                log.warn("Failed to expire mock session {}: {}", session.getId(), e.getMessage());
            }
        }
        metrics.recordBackgroundJob("mock_expiry", true, expired);
        log.info("Mock session expiry job processed candidates={} expired={}", candidates.size(), expired);
        return expired;
    }

    /**
     * Recompute readiness for recently active workspaces (deterministic; no user context AI).
     */
    @Transactional
    public int refreshActiveReadiness() {
        int days = Math.max(1, properties.getJobs().getReadinessActiveDays());
        int batch = Math.max(1, Math.min(200, properties.getJobs().getReadinessRefreshBatchSize()));
        Instant since = Instant.now().minus(days, ChronoUnit.DAYS);
        List<InterviewPrepWorkspace> workspaces = prepRepository.findActiveWorkspacesUpdatedSince(since, batch);
        int ok = 0;
        for (InterviewPrepWorkspace ws : workspaces) {
            try {
                UserPrincipal system = systemPrincipal(ws.getTenantId(), ws.getOwnerUserId());
                // Deterministic only — no AI explanations on the scheduled path
                learningService.readinessScore(system, ws.getId(), false);
                ok++;
            } catch (RuntimeException e) {
                log.warn("Readiness refresh failed for workspace {}: {}", ws.getId(), e.getMessage());
            }
        }
        metrics.recordBackgroundJob("readiness_refresh", true, ok);
        log.info("Readiness refresh job workspaces={} refreshed={}", workspaces.size(), ok);
        return ok;
    }

    /**
     * Refresh learning plans that are stale (last plan event older than threshold, or never generated).
     */
    @Transactional
    public int refreshStaleLearningPlans() {
        int hours = Math.max(1, properties.getJobs().getLearningStaleHours());
        int batch = Math.max(1, Math.min(100, properties.getJobs().getLearningRefreshBatchSize()));
        Instant since = Instant.now().minus(hours, ChronoUnit.HOURS);
        Instant activeWindow = Instant.now().minus(Math.max(1, properties.getJobs().getReadinessActiveDays()), ChronoUnit.DAYS);
        List<InterviewPrepWorkspace> workspaces =
                prepRepository.findActiveWorkspacesUpdatedSince(activeWindow, batch * 3);
        int refreshed = 0;
        for (InterviewPrepWorkspace ws : workspaces) {
            if (refreshed >= batch) {
                break;
            }
            try {
                List<LearningPlanItem> items =
                        prepRepository.listLearningItems(ws.getTenantId(), ws.getId());
                boolean stale = items.isEmpty()
                        || items.stream()
                                .map(LearningPlanItem::getUpdatedAt)
                                .filter(t -> t != null)
                                .max(Instant::compareTo)
                                .map(t -> t.isBefore(since))
                                .orElse(true);
                if (!stale) {
                    continue;
                }
                UserPrincipal system = systemPrincipal(ws.getTenantId(), ws.getOwnerUserId());
                // Deterministic plan rebuild only — no AI assist on the scheduled path
                learningService.refreshPlan(system, ws.getId(), false);
                refreshed++;
            } catch (RuntimeException e) {
                log.warn("Learning plan refresh failed for workspace {}: {}", ws.getId(), e.getMessage());
            }
        }
        metrics.recordBackgroundJob("learning_refresh", true, refreshed);
        log.info("Learning plan refresh job refreshed={}", refreshed);
        return refreshed;
    }

    private static UserPrincipal systemPrincipal(UUID tenantId, UUID ownerUserId) {
        return new UserPrincipal(
                tenantId,
                ownerUserId,
                "ii-maintenance@system.local",
                "n/a",
                true,
                Set.of("CANDIDATE", "MEMBER", "PLATFORM_ADMIN"));
    }
}
