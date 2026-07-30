package com.aijobhunter.applicationmanagement.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.aijobhunter.applicationmanagement.application.dto.ApplicationManagementDtos.CreateApplicationRequest;
import com.aijobhunter.applicationmanagement.application.dto.ApplicationManagementDtos.StatusUpdateRequest;
import com.aijobhunter.applicationmanagement.application.mapper.ApplicationMapper;
import com.aijobhunter.applicationmanagement.application.port.ApplicationRepositoryPort;
import com.aijobhunter.applicationmanagement.application.port.JobQueryPort;
import com.aijobhunter.applicationmanagement.application.port.JobSnapshot;
import com.aijobhunter.applicationmanagement.application.port.ProfileQueryPort;
import com.aijobhunter.applicationmanagement.application.port.ProfileSnapshot;
import com.aijobhunter.applicationmanagement.application.port.ResumeOptimizationQueryPort;
import com.aijobhunter.applicationmanagement.application.workflow.ApplicationStatusWorkflow;
import com.aijobhunter.applicationmanagement.domain.model.ApplicationStatus;
import com.aijobhunter.applicationmanagement.domain.model.JobApplicationAggregate;
import com.aijobhunter.common.error.ApiException;
import com.aijobhunter.common.security.UserPrincipal;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ApplicationManagementApplicationServiceTest {

    @Mock
    ProfileQueryPort profileQueryPort;

    @Mock
    JobQueryPort jobQueryPort;

    @Mock
    ResumeOptimizationQueryPort optimizationQueryPort;

    @Mock
    ApplicationRepositoryPort repository;

    ApplicationManagementApplicationService service;
    UserPrincipal principal;
    UUID profileId;
    UUID jobId;

    @BeforeEach
    void setUp() {
        ObjectMapper om = new ObjectMapper().findAndRegisterModules();
        service = new ApplicationManagementApplicationService(
                profileQueryPort,
                jobQueryPort,
                optimizationQueryPort,
                repository,
                new ApplicationMapper(om),
                new ApplicationStatusWorkflow());
        principal = new UserPrincipal(
                UUID.randomUUID(), UUID.randomUUID(), "u@example.com", "n/a", true, Set.of("CANDIDATE", "MEMBER"));
        profileId = UUID.randomUUID();
        jobId = UUID.randomUUID();
    }

    @Test
    void createAndTransitionApplication() {
        when(profileQueryPort.getProfile(principal, profileId)).thenReturn(new ProfileSnapshot(profileId));
        when(jobQueryPort.findJob(principal.getTenantId(), jobId))
                .thenReturn(Optional.of(new JobSnapshot(jobId, "Backend Engineer", "Acme")));
        when(repository.findByProfileAndJob(principal.getTenantId(), profileId, jobId)).thenReturn(Optional.empty());
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(repository.listTimeline(any())).thenReturn(List.of());
        when(repository.listActivity(any())).thenReturn(List.of());

        var created = service.create(
                principal,
                new CreateApplicationRequest(
                        profileId, jobId, null, null, "Pat Recruiter", "pat@acme.com", null, "Acme", "Interested", null, null, null));

        assertEquals(ApplicationStatus.DRAFT, created.status());
        assertEquals(profileId, created.profileId());
        assertEquals(jobId, created.jobId());
        assertEquals("Pat Recruiter", created.recruiterName());
        verify(repository).saveAudit(any());
        verify(repository).saveAnalytics(any());

        JobApplicationAggregate existing = new JobApplicationAggregate(
                created.id(),
                principal.getTenantId(),
                principal.getUserId(),
                profileId,
                jobId,
                null,
                null,
                "Backend Engineer",
                "Acme");
        when(repository.findByIdAndTenant(created.id(), principal.getTenantId())).thenReturn(Optional.of(existing));

        var updated = service.updateStatus(
                principal,
                created.id(),
                new StatusUpdateRequest(ApplicationStatus.APPLIED, "Submitted", null, null, null, null, "Sent resume"));

        assertEquals(ApplicationStatus.APPLIED, updated.status());
        assertEquals(2, updated.statusVersion());
    }

    @Test
    void rejectsDuplicateApplication() {
        when(profileQueryPort.getProfile(any(), any())).thenReturn(new ProfileSnapshot(profileId));
        when(jobQueryPort.findJob(any(), any()))
                .thenReturn(Optional.of(new JobSnapshot(jobId, "T", "C")));
        when(repository.findByProfileAndJob(any(), any(), any()))
                .thenReturn(Optional.of(new JobApplicationAggregate(
                        UUID.randomUUID(),
                        principal.getTenantId(),
                        principal.getUserId(),
                        profileId,
                        jobId,
                        null,
                        null,
                        "T",
                        "C")));

        assertThrows(
                ApiException.class,
                () -> service.create(
                        principal,
                        new CreateApplicationRequest(
                                profileId, jobId, null, null, null, null, null, null, null, null, null, null)));
    }
}
