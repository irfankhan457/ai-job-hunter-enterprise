package com.aijobhunter.recruiterintelligence.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.aijobhunter.common.error.ApiException;
import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.recruiterintelligence.application.dto.RecruiterIntelligenceDtos.CreateCommunicationRequest;
import com.aijobhunter.recruiterintelligence.application.dto.RecruiterIntelligenceDtos.CreateFollowUpRequest;
import com.aijobhunter.recruiterintelligence.application.dto.RecruiterIntelligenceDtos.CreateRecruiterRequest;
import com.aijobhunter.recruiterintelligence.application.mapper.RecruiterIntelligenceMapper;
import com.aijobhunter.recruiterintelligence.application.port.ApplicationQueryPort;
import com.aijobhunter.recruiterintelligence.application.port.ApplicationSnapshot;
import com.aijobhunter.recruiterintelligence.application.port.CompanyQueryPort;
import com.aijobhunter.recruiterintelligence.application.port.CompanySnapshot;
import com.aijobhunter.recruiterintelligence.application.port.ProfileQueryPort;
import com.aijobhunter.recruiterintelligence.application.port.RecruiterIntelligenceAIPort;
import com.aijobhunter.recruiterintelligence.application.port.RecruiterRepositoryPort;
import com.aijobhunter.recruiterintelligence.domain.model.CommunicationChannel;
import com.aijobhunter.recruiterintelligence.domain.model.CommunicationDirection;
import com.aijobhunter.recruiterintelligence.domain.model.RecruiterContact;
import com.aijobhunter.recruiterintelligence.domain.model.RecruiterPriority;
import com.aijobhunter.recruiterintelligence.domain.model.RecruiterStatus;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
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
class RecruiterIntelligenceApplicationServiceTest {

    @Mock
    RecruiterRepositoryPort repository;

    @Mock
    RecruiterIntelligenceAIPort aiPort;

    @Mock
    CompanyQueryPort companyQueryPort;

    @Mock
    ApplicationQueryPort applicationQueryPort;

    @Mock
    ProfileQueryPort profileQueryPort;

    RecruiterIntelligenceApplicationService service;
    UserPrincipal principal;
    UUID tenantId;
    UUID userId;

    @BeforeEach
    void setUp() {
        tenantId = UUID.randomUUID();
        userId = UUID.randomUUID();
        principal = new UserPrincipal(userId, tenantId, "u@example.com", "n/a", true, Set.of("MEMBER"));
        service = new RecruiterIntelligenceApplicationService(
                repository,
                new RecruiterIntelligenceMapper(new ObjectMapper()),
                aiPort,
                companyQueryPort,
                applicationQueryPort,
                profileQueryPort);
    }

    @Test
    void createWithCompany() {
        UUID companyId = UUID.randomUUID();
        when(companyQueryPort.findCompany(principal, companyId))
                .thenReturn(Optional.of(new CompanySnapshot(companyId, "Val Co", "val.example")));
        when(repository.findByEmailNorm(eq(tenantId), eq(userId), any())).thenReturn(Optional.empty());
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var res = service.create(
                principal,
                new CreateRecruiterRequest(
                        "Jane Recruiter",
                        "jane@val.example",
                        "+1",
                        "https://linkedin.com/in/jane",
                        "TA Lead",
                        companyId,
                        RecruiterStatus.ACTIVE,
                        RecruiterPriority.HIGH,
                        List.of("java", "platform"),
                        40.0,
                        4,
                        null,
                        "Met at conference"));
        assertEquals("Jane Recruiter", res.fullName());
        assertEquals(companyId, res.companyId());
        assertEquals("Val Co", res.companyName());
        assertEquals(RecruiterPriority.HIGH, res.priority());
    }

    @Test
    void createRejectsDuplicateEmail() {
        when(repository.findByEmailNorm(tenantId, userId, "jane@val.example"))
                .thenReturn(Optional.of(new RecruiterContact(UUID.randomUUID(), tenantId, userId, "Existing")));
        assertThrows(
                ApiException.class,
                () -> service.create(
                        principal,
                        new CreateRecruiterRequest(
                                "Jane", "jane@val.example", null, null, null, null, null, null, null, null, null, null,
                                null)));
        verify(repository, never()).save(any());
    }

    @Test
    void generateInsights() {
        UUID id = UUID.randomUUID();
        RecruiterContact contact = new RecruiterContact(id, tenantId, userId, "Jane");
        when(repository.findById(tenantId, id)).thenReturn(Optional.of(contact));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(aiPort.generateInsights(eq(contact), any()))
                .thenReturn(new RecruiterIntelligenceAIPort.InsightsResult(
                        Optional.of("Summary"),
                        Optional.of("Insights"),
                        0.8,
                        "stub",
                        "recruiter.intelligence.insights",
                        "1.0.0",
                        "r1",
                        10,
                        "ok"));
        var insights = service.generateInsights(principal, id);
        assertEquals("Summary", insights.aiSummary());
        assertEquals("Insights", insights.communicationInsights());
        verify(repository).saveAudit(any());
    }

    @Test
    void logCommunicationUpdatesContact() {
        UUID id = UUID.randomUUID();
        RecruiterContact contact = new RecruiterContact(id, tenantId, userId, "Jane");
        when(repository.findById(tenantId, id)).thenReturn(Optional.of(contact));
        when(repository.saveCommunication(any())).thenAnswer(inv -> inv.getArgument(0));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var res = service.addCommunication(
                principal,
                id,
                new CreateCommunicationRequest(
                        CommunicationChannel.EMAIL,
                        CommunicationDirection.OUTBOUND,
                        "Follow up",
                        "Hi Jane",
                        Instant.parse("2026-08-01T10:00:00Z"),
                        null));
        assertEquals(CommunicationChannel.EMAIL, res.channel());
        assertTrue(contact.getRelationshipScore() >= 2);
        assertTrue(contact.getLastContactedAt() != null);
    }

    @Test
    void scheduleFollowUp() {
        UUID id = UUID.randomUUID();
        when(repository.findById(tenantId, id))
                .thenReturn(Optional.of(new RecruiterContact(id, tenantId, userId, "Jane")));
        when(repository.saveFollowUp(any())).thenAnswer(inv -> inv.getArgument(0));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        Instant due = Instant.parse("2026-08-10T12:00:00Z");
        var fu = service.scheduleFollowUp(principal, id, new CreateFollowUpRequest(due, due, "Ping Jane"));
        assertEquals(due, fu.dueAt());
        assertEquals("Ping Jane", fu.message());
    }

    @Test
    void linkApplication() {
        UUID rid = UUID.randomUUID();
        UUID appId = UUID.randomUUID();
        UUID profileId = UUID.randomUUID();
        UUID jobId = UUID.randomUUID();
        when(repository.findById(tenantId, rid))
                .thenReturn(Optional.of(new RecruiterContact(rid, tenantId, userId, "Jane")));
        when(applicationQueryPort.findApplication(principal, appId))
                .thenReturn(Optional.of(new ApplicationSnapshot(appId, profileId, jobId, "APPLIED")));
        when(repository.findApplicationLink(tenantId, rid, appId))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(
                        new com.aijobhunter.recruiterintelligence.domain.model.RecruiterApplicationLink(
                                UUID.randomUUID(), tenantId, rid, appId, userId)));
        when(repository.saveApplicationLink(any())).thenAnswer(inv -> inv.getArgument(0));
        when(profileQueryPort.findProfile(principal, profileId)).thenReturn(Optional.empty());

        var link = service.linkApplication(principal, rid, appId);
        assertEquals(appId, link.applicationId());
        assertEquals("APPLIED", link.status());
    }

    @Test
    void analytics() {
        when(repository.countByOwner(tenantId, userId)).thenReturn(3L);
        when(repository.countByOwnerAndStatus(tenantId, userId, RecruiterStatus.ACTIVE)).thenReturn(2L);
        when(repository.countFavorites(tenantId, userId)).thenReturn(1L);
        when(repository.countOpenFollowUps(tenantId, userId)).thenReturn(1L);
        when(repository.averageRelationshipScore(tenantId, userId)).thenReturn(55.0);
        when(repository.listByOwner(tenantId, userId)).thenReturn(List.of());
        var a = service.analytics(principal);
        assertEquals(3, a.totalRecruiters());
        assertEquals(2, a.activeRecruiters());
        assertEquals(55.0, a.averageRelationshipScore());
    }
}
