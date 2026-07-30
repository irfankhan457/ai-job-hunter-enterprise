package com.aijobhunter.candidateintelligence.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.aijobhunter.candidateintelligence.application.mapper.IntelligenceReportMapper;
import com.aijobhunter.candidateintelligence.application.pipeline.CandidateAnalysisEngine;
import com.aijobhunter.candidateintelligence.application.port.AnalysisRepositoryPort;
import com.aijobhunter.candidateintelligence.application.port.IntelligenceAIPort;
import com.aijobhunter.candidateintelligence.application.port.ProfileQueryPort;
import com.aijobhunter.candidateintelligence.application.port.ProfileSnapshot;
import com.aijobhunter.candidateintelligence.application.port.ProfileSnapshot.SkillSnapshot;
import com.aijobhunter.candidateintelligence.domain.model.IntelligenceAnalysisRecord;
import com.aijobhunter.common.security.UserPrincipal;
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
class CandidateIntelligenceApplicationServiceTest {

    @Mock
    ProfileQueryPort profileQueryPort;

    @Mock
    IntelligenceAIPort intelligenceAIPort;

    @Mock
    AnalysisRepositoryPort repository;

    CandidateIntelligenceApplicationService service;
    UserPrincipal principal;
    UUID profileId;

    @BeforeEach
    void setUp() {
        service = new CandidateIntelligenceApplicationService(
                profileQueryPort,
                new CandidateAnalysisEngine(),
                intelligenceAIPort,
                repository,
                new IntelligenceReportMapper(new ObjectMapper().findAndRegisterModules()));
        principal = new UserPrincipal(
                UUID.randomUUID(), UUID.randomUUID(), "u@ex.com", "x", true, Set.of("CANDIDATE"));
        profileId = UUID.randomUUID();
    }

    @Test
    void analyzePersistsReportAndAudit() {
        ProfileSnapshot profile = new ProfileSnapshot(
                profileId,
                "Sam",
                "Backend Engineer",
                "Java developer with APIs.",
                "sam@ex.com",
                "MID",
                4,
                List.of(
                        new SkillSnapshot("Java"),
                        new SkillSnapshot("Spring"),
                        new SkillSnapshot("PostgreSQL")),
                List.of(),
                List.of(),
                List.of(),
                0);
        when(profileQueryPort.getProfile(principal, profileId)).thenReturn(profile);
        when(intelligenceAIPort.enrich(any(), any()))
                .thenReturn(new IntelligenceAIPort.Enrichment(
                        Optional.of("AI summary"),
                        Optional.of("AI explanation"),
                        "candidate.intelligence.enrich",
                        "1.0.0",
                        "stub",
                        "req-1",
                        10,
                        "ai.enrich"));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var response = service.analyze(principal, profileId);

        assertEquals(profileId, response.profileId());
        assertNotNull(response.analysisId());
        assertTrue(response.careerStrengthScore() >= 0);
        ArgumentCaptor<IntelligenceAnalysisRecord> captor = ArgumentCaptor.forClass(IntelligenceAnalysisRecord.class);
        verify(repository).save(captor.capture());
        assertEquals(profileId, captor.getValue().getProfileId());
        verify(repository).saveAudit(any());
    }
}
