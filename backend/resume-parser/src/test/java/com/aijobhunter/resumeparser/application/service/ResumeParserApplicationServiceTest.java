package com.aijobhunter.resumeparser.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.resumeparser.application.mapper.ResumeParseMapper;
import com.aijobhunter.resumeparser.application.pipeline.ConfidenceScorer;
import com.aijobhunter.resumeparser.application.pipeline.EntityExtractor;
import com.aijobhunter.resumeparser.application.pipeline.ResumeParsingPipeline;
import com.aijobhunter.resumeparser.application.pipeline.SectionDetector;
import com.aijobhunter.resumeparser.application.pipeline.TextNormalizer;
import com.aijobhunter.resumeparser.application.port.DocumentContentPort;
import com.aijobhunter.resumeparser.application.port.ProfileSyncPort;
import com.aijobhunter.resumeparser.application.port.ResumeParseRepositoryPort;
import com.aijobhunter.resumeparser.domain.model.ResumeParseRecord;
import com.aijobhunter.resumeparser.infrastructure.extract.PlainTextExtractor;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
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
class ResumeParserApplicationServiceTest {

    @Mock
    DocumentContentPort documentContentPort;
    @Mock
    ResumeParseRepositoryPort repository;
    @Mock
    ProfileSyncPort profileSyncPort;

    ResumeParserApplicationService service;
    UserPrincipal principal;
    UUID documentId;

    @BeforeEach
    void setUp() {
        ResumeParsingPipeline pipeline = new ResumeParsingPipeline(
                List.of(new PlainTextExtractor()),
                new TextNormalizer(),
                new SectionDetector(),
                new EntityExtractor(),
                new ConfidenceScorer());
        service = new ResumeParserApplicationService(
                documentContentPort,
                pipeline,
                repository,
                profileSyncPort,
                new ResumeParseMapper(new ObjectMapper()));
        principal = new UserPrincipal(
                UUID.randomUUID(), UUID.randomUUID(), "u@ex.com", "x", true, Set.of("CANDIDATE"));
        documentId = UUID.randomUUID();
    }

    @Test
    void parseLoadsFromDocumentPlatformAndSyncsProfile() {
        String resume =
                """
                Jane Doe
                jane@example.com

                SUMMARY
                Backend engineer.

                SKILLS
                Java, Spring

                EXPERIENCE
                Engineer at Acme
                2020 - Present

                EDUCATION
                State University
                """;
        byte[] bytes = resume.getBytes(StandardCharsets.UTF_8);
        when(documentContentPort.load(eq(principal), eq(documentId)))
                .thenReturn(new DocumentContentPort.DocumentContent(
                        documentId,
                        "jane.txt",
                        "text/plain",
                        "txt",
                        "key",
                        new ByteArrayInputStream(bytes),
                        bytes.length));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        UUID profileId = UUID.randomUUID();
        when(profileSyncPort.syncToProfile(eq(principal), any(), eq(documentId)))
                .thenReturn(Optional.of(profileId));

        var response = service.parseDocument(principal, documentId, true);
        assertNotNull(response.parseId());
        assertEquals(documentId, response.documentId());
        assertEquals("Jane Doe", response.resume().fullName());
        assertEquals(profileId, response.profileId());
        assertTrue(response.confidenceScore() > 0);

        ArgumentCaptor<ResumeParseRecord> captor = ArgumentCaptor.forClass(ResumeParseRecord.class);
        verify(repository).save(captor.capture());
        assertEquals(profileId, captor.getValue().getProfileId());
    }
}
