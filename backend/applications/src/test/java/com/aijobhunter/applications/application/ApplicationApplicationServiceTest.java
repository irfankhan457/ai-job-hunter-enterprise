package com.aijobhunter.applications.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.aijobhunter.applications.domain.model.JobApplication;
import com.aijobhunter.applications.domain.port.in.ApplicationCommands.CreateCommand;
import com.aijobhunter.applications.domain.port.out.ApplicationRepositoryPort;
import com.aijobhunter.common.ddd.DomainEventPublisher;
import com.aijobhunter.common.error.ApiException;
import com.aijobhunter.common.port.JobQueryPort;
import com.aijobhunter.common.port.JobQueryPort.JobSnapshot;
import com.aijobhunter.common.port.ProfileQueryPort;
import com.aijobhunter.common.port.ProfileQueryPort.ProfileSnapshot;
import com.aijobhunter.common.security.UserPrincipal;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ApplicationApplicationServiceTest {

    private ApplicationRepositoryPort repository;
    private ProfileQueryPort profileQueryPort;
    private JobQueryPort jobQueryPort;
    private DomainEventPublisher publisher;
    private ApplicationApplicationService service;
    private UserPrincipal principal;
    private ProfileSnapshot profile;
    private JobSnapshot job;

    @BeforeEach
    void setUp() {
        repository = mock(ApplicationRepositoryPort.class);
        profileQueryPort = mock(ProfileQueryPort.class);
        jobQueryPort = mock(JobQueryPort.class);
        publisher = mock(DomainEventPublisher.class);
        service = new ApplicationApplicationService(repository, profileQueryPort, jobQueryPort, publisher);

        UUID tenantId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        principal = new UserPrincipal(userId, tenantId, "u@t.com", "h", true, Set.of("MEMBER"));
        profile = new ProfileSnapshot(
                UUID.randomUUID(), tenantId, userId, "h", "s", "l", "ANY", "MID", null, null, "USD", "", List.of());
        job = new JobSnapshot(
                UUID.randomUUID(),
                tenantId,
                "Engineer",
                "Acme",
                "Remote",
                true,
                "MID",
                "FULL_TIME",
                null,
                null,
                "USD",
                "desc",
                "Java",
                null);

        when(profileQueryPort.requireMine(tenantId, userId)).thenReturn(profile);
        when(jobQueryPort.require(tenantId, job.id())).thenReturn(job);
        when(repository.save(any(JobApplication.class))).thenAnswer(inv -> inv.getArgument(0));
        when(repository.saveTimeline(any())).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void createPublishesDomainEvents() {
        when(repository.findByUserAndJob(principal.getTenantId(), principal.getUserId(), job.id()))
                .thenReturn(Optional.empty());

        var view = service.create(principal, new CreateCommand(job.id(), "note"));
        assertEquals(job.id(), view.jobId());
        assertEquals("Engineer", view.jobTitle());
        verify(publisher).publishAll(any());
    }

    @Test
    void createDuplicateThrowsConflict() {
        when(repository.findByUserAndJob(principal.getTenantId(), principal.getUserId(), job.id()))
                .thenReturn(Optional.of(mock(JobApplication.class)));
        assertThrows(ApiException.class, () -> service.create(principal, new CreateCommand(job.id(), null)));
    }
}
