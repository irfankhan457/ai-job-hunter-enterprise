package com.aijobhunter.matching.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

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
import com.aijobhunter.matching.domain.port.in.MatchingCommands.RunCommand;
import com.aijobhunter.matching.domain.port.in.MatchingCommands.RunResult;
import com.aijobhunter.matching.domain.port.in.MatchingCommands.UpdateStatusCommand;
import com.aijobhunter.matching.domain.port.out.JobMatchRepositoryPort;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MatchingApplicationServiceTest {

    private JobMatchRepositoryPort matchRepository;
    private MatchScorer scorer;
    private ProfileQueryPort profileQueryPort;
    private JobQueryPort jobQueryPort;
    private MatchingApplicationService service;
    private UserPrincipal principal;
    private ProfileSnapshot profile;

    @BeforeEach
    void setUp() {
        matchRepository = mock(JobMatchRepositoryPort.class);
        scorer = mock(MatchScorer.class);
        profileQueryPort = mock(ProfileQueryPort.class);
        jobQueryPort = mock(JobQueryPort.class);
        service = new MatchingApplicationService(
                matchRepository, scorer, profileQueryPort, jobQueryPort, mock(MatchExplanationPort.class), false);
        UUID tenantId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        principal = new UserPrincipal(userId, tenantId, "u@t.com", "h", true, Set.of("MEMBER"));
        profile = new ProfileSnapshot(
                UUID.randomUUID(), tenantId, userId, "Eng", "s", "R", "REMOTE", "SENIOR", null, null, "USD", "", List.of("Java"));
        when(profileQueryPort.requireMine(tenantId, userId)).thenReturn(profile);
    }

    @Test
    void emptyJobsReturnsZeroMatches() {
        when(jobQueryPort.listActive(principal.getTenantId())).thenReturn(List.of());
        RunResult result = service.run(principal, new RunCommand(0.0, false));
        assertEquals(0, result.matchCount());
    }

    @Test
    void minScoreFiltersLowMatches() {
        JobSnapshot job = job("Role");
        when(jobQueryPort.listActive(principal.getTenantId())).thenReturn(List.of(job));
        when(scorer.score(profile, job))
                .thenReturn(new MatchScoreBreakdown(10, 0, 0, 0, 0, 10));
        RunResult result = service.run(principal, new RunCommand(50.0, false));
        assertEquals(0, result.matchCount());
    }

    @Test
    void invalidStatusThrows() {
        JobMatch match = new JobMatch(
                UUID.randomUUID(), principal.getTenantId(), profile.id(), UUID.randomUUID(), 80, "e", "b");
        when(matchRepository.findById(principal.getTenantId(), match.getId())).thenReturn(Optional.of(match));
        assertThrows(
                ApiException.class,
                () -> service.updateStatus(principal, match.getId(), new UpdateStatusCommand("NOPE")));
    }

    private JobSnapshot job(String title) {
        return new JobSnapshot(
                UUID.randomUUID(),
                principal.getTenantId(),
                title,
                "Co",
                "Remote",
                true,
                "SENIOR",
                "FULL_TIME",
                null,
                null,
                "USD",
                "desc",
                "Java",
                null);
    }
}
