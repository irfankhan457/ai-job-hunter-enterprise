package com.aijobhunter.companyintelligence.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.aijobhunter.common.error.ApiException;
import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.companyintelligence.application.dto.CompanyIntelligenceDtos.CreateCompanyRequest;
import com.aijobhunter.companyintelligence.application.dto.CompanyIntelligenceDtos.CreateNoteRequest;
import com.aijobhunter.companyintelligence.application.dto.CompanyIntelligenceDtos.UpdateCompanyRequest;
import com.aijobhunter.companyintelligence.application.mapper.CompanyIntelligenceMapper;
import com.aijobhunter.companyintelligence.application.port.ApplicationQueryPort;
import com.aijobhunter.companyintelligence.application.port.ApplicationSnapshot;
import com.aijobhunter.companyintelligence.application.port.CompanyIntelligenceAIPort;
import com.aijobhunter.companyintelligence.application.port.CompanyRepositoryPort;
import com.aijobhunter.companyintelligence.application.port.JobQueryPort;
import com.aijobhunter.companyintelligence.application.port.JobSnapshot;
import com.aijobhunter.companyintelligence.application.port.ProfileQueryPort;
import com.aijobhunter.companyintelligence.domain.model.CompanyProfile;
import com.aijobhunter.companyintelligence.domain.model.CompanySize;
import com.aijobhunter.companyintelligence.domain.model.HiringStatus;
import com.aijobhunter.companyintelligence.domain.model.WorkModel;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CompanyIntelligenceApplicationServiceTest {

    @Mock
    CompanyRepositoryPort repository;

    @Mock
    CompanyIntelligenceAIPort aiPort;

    @Mock
    JobQueryPort jobQueryPort;

    @Mock
    ApplicationQueryPort applicationQueryPort;

    @Mock
    ProfileQueryPort profileQueryPort;

    CompanyIntelligenceApplicationService service;
    UserPrincipal principal;
    UUID tenantId;
    UUID userId;

    @BeforeEach
    void setUp() {
        tenantId = UUID.randomUUID();
        userId = UUID.randomUUID();
        principal = new UserPrincipal(userId, tenantId, "u@example.com", "n/a", true, Set.of("MEMBER"));
        service = new CompanyIntelligenceApplicationService(
                repository,
                new CompanyIntelligenceMapper(new ObjectMapper()),
                aiPort,
                jobQueryPort,
                applicationQueryPort,
                profileQueryPort);
    }

    @Test
    void createPersistsCompany() {
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var req = new CreateCompanyRequest(
                "Val Systems",
                "val.example",
                "Software",
                CompanySize.MID,
                "Remote",
                List.of("SF", "NYC"),
                List.of("Java", "Kubernetes"),
                List.of("Platform eng hiring"),
                HiringStatus.ACTIVE,
                150000,
                200000,
                "USD",
                List.of("Equity", "Health"),
                WorkModel.HYBRID,
                true,
                null,
                List.of("Phone", "Tech", "System design"),
                "Collaborative",
                List.of("ownership"),
                "https://val.example",
                "Cloud platform company",
                "Met at conference");

        var response = service.create(principal, req);
        assertEquals("Val Systems", response.name());
        assertEquals(CompanySize.MID, response.companySize());
        assertTrue(response.visaSponsorship());
        assertEquals(List.of("Java", "Kubernetes"), response.technologyStack());
        verify(repository).save(any(CompanyProfile.class));
    }

    @Test
    void updateRejectsOtherOwner() {
        UUID companyId = UUID.randomUUID();
        CompanyProfile other = new CompanyProfile(companyId, tenantId, UUID.randomUUID(), "Other Co");
        when(repository.findById(tenantId, companyId)).thenReturn(Optional.of(other));

        assertThrows(
                ApiException.class,
                () -> service.update(
                        principal,
                        companyId,
                        new UpdateCompanyRequest(
                                "X", null, null, null, null, null, null, null, null, null, null, null, null, null, null,
                                null, null, null, null, null, null, null)));
    }

    @Test
    void generateInsightsAppliesAiResult() {
        UUID companyId = UUID.randomUUID();
        CompanyProfile company = new CompanyProfile(companyId, tenantId, userId, "Acme");
        when(repository.findById(tenantId, companyId)).thenReturn(Optional.of(company));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(aiPort.generateInsights(eq(company), any()))
                .thenReturn(new CompanyIntelligenceAIPort.InsightsResult(
                        Optional.of("Summary text"),
                        Optional.of("Risk text"),
                        Optional.of("Hiring text"),
                        0.8,
                        "stub",
                        "company.intelligence.insights",
                        "1.0.0",
                        "req-1",
                        42,
                        "ok"));

        var insights = service.generateInsights(principal, companyId);
        assertEquals("Summary text", insights.aiSummary());
        assertEquals("Risk text", insights.aiRiskAssessment());
        assertEquals("Hiring text", insights.aiHiringInsights());
        verify(repository).saveAudit(any());
    }

    @Test
    void linkJobValidatesViaJobPort() {
        UUID companyId = UUID.randomUUID();
        UUID jobId = UUID.randomUUID();
        CompanyProfile company = new CompanyProfile(companyId, tenantId, userId, "Acme");
        when(repository.findById(tenantId, companyId)).thenReturn(Optional.of(company));
        when(jobQueryPort.findJob(tenantId, jobId))
                .thenReturn(Optional.of(new JobSnapshot(jobId, "SE", "Acme")));
        when(repository.findJobLink(tenantId, companyId, jobId)).thenReturn(Optional.empty(), Optional.of(
                new com.aijobhunter.companyintelligence.domain.model.CompanyJobLink(
                        UUID.randomUUID(), tenantId, companyId, jobId, userId)));
        when(repository.saveJobLink(any())).thenAnswer(inv -> inv.getArgument(0));

        var link = service.linkJob(principal, companyId, jobId);
        assertEquals(jobId, link.jobId());
        assertEquals("SE", link.jobTitle());
    }

    @Test
    void linkJobNotFound() {
        UUID companyId = UUID.randomUUID();
        UUID jobId = UUID.randomUUID();
        when(repository.findById(tenantId, companyId))
                .thenReturn(Optional.of(new CompanyProfile(companyId, tenantId, userId, "Acme")));
        when(jobQueryPort.findJob(tenantId, jobId)).thenReturn(Optional.empty());
        assertThrows(ApiException.class, () -> service.linkJob(principal, companyId, jobId));
        verify(repository, never()).saveJobLink(any());
    }

    @Test
    void linkApplicationValidatesViaApplicationPort() {
        UUID companyId = UUID.randomUUID();
        UUID appId = UUID.randomUUID();
        UUID profileId = UUID.randomUUID();
        UUID jobId = UUID.randomUUID();
        when(repository.findById(tenantId, companyId))
                .thenReturn(Optional.of(new CompanyProfile(companyId, tenantId, userId, "Acme")));
        when(applicationQueryPort.findApplication(principal, appId))
                .thenReturn(Optional.of(new ApplicationSnapshot(appId, profileId, jobId, "APPLIED")));
        when(repository.findApplicationLink(tenantId, companyId, appId))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(
                        new com.aijobhunter.companyintelligence.domain.model.CompanyApplicationLink(
                                UUID.randomUUID(), tenantId, companyId, appId, userId)));
        when(repository.saveApplicationLink(any())).thenAnswer(inv -> inv.getArgument(0));
        when(profileQueryPort.findProfile(principal, profileId)).thenReturn(Optional.empty());

        var link = service.linkApplication(principal, companyId, appId);
        assertEquals(appId, link.applicationId());
        assertEquals("APPLIED", link.status());
    }

    @Test
    void addNoteAndWatchlist() {
        UUID companyId = UUID.randomUUID();
        CompanyProfile company = new CompanyProfile(companyId, tenantId, userId, "Acme");
        when(repository.findById(tenantId, companyId)).thenReturn(Optional.of(company));
        when(repository.saveNote(any())).thenAnswer(inv -> inv.getArgument(0));
        when(repository.isOnWatchlist(tenantId, userId, companyId)).thenReturn(false, true);
        when(repository.saveWatchlist(any())).thenAnswer(inv -> inv.getArgument(0));

        var note = service.addNote(principal, companyId, new CreateNoteRequest("Met recruiter Jane"));
        assertNotNull(note.id());
        assertEquals("Met recruiter Jane", note.body());

        var watched = service.addToWatchlist(principal, companyId);
        assertTrue(watched.onWatchlist());
        ArgumentCaptor<com.aijobhunter.companyintelligence.domain.model.CompanyWatchlistEntry> cap =
                ArgumentCaptor.forClass(com.aijobhunter.companyintelligence.domain.model.CompanyWatchlistEntry.class);
        verify(repository).saveWatchlist(cap.capture());
        assertEquals(companyId, cap.getValue().getCompanyId());
    }

    @Test
    void salaryRangeValidation() {
        var req = new CreateCompanyRequest(
                "Bad Co",
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                200000,
                100000,
                "USD",
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null);
        assertThrows(ApiException.class, () -> service.create(principal, req));
    }

    @Test
    void listSearchDelegates() {
        when(repository.search(tenantId, userId, "val"))
                .thenReturn(List.of(new CompanyProfile(UUID.randomUUID(), tenantId, userId, "Val")));
        when(repository.isOnWatchlist(eq(tenantId), eq(userId), any())).thenReturn(false);
        var list = service.list(principal, "val");
        assertEquals(1, list.size());
        assertFalse(list.getFirst().onWatchlist());
    }
}
