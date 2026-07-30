package com.aijobhunter.ai.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.aijobhunter.ai.domain.DocumentStatus;
import com.aijobhunter.ai.domain.DocumentType;
import com.aijobhunter.ai.domain.GeneratedDocument;
import com.aijobhunter.ai.gateway.AiGateway;
import com.aijobhunter.ai.gateway.LlmResponse;
import com.aijobhunter.ai.repo.GeneratedDocumentRepository;
import com.aijobhunter.ai.web.dto.AiDtos.DocumentResponse;
import com.aijobhunter.ai.web.dto.AiDtos.GenerateDocumentRequest;
import com.aijobhunter.common.error.ApiException;
import com.aijobhunter.common.security.UserPrincipal;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DocumentGenerationServiceTest {

    private AiGateway aiGateway;
    private GeneratedDocumentRepository documentRepository;
    private DocumentGenerationService service;
    private UserPrincipal principal;

    @BeforeEach
    void setUp() {
        aiGateway = mock(AiGateway.class);
        documentRepository = mock(GeneratedDocumentRepository.class);
        service = new DocumentGenerationService(aiGateway, documentRepository);
        principal = new UserPrincipal(
                UUID.randomUUID(), UUID.randomUUID(), "u@t.com", "h", true, Set.of("MEMBER"));
    }

    @Test
    void tailorResumeCreatesDraftVersion() {
        UUID profileId = UUID.randomUUID();
        when(documentRepository.findMaxVersionWithoutJob(
                        eq(principal.getTenantId()), eq(profileId), eq(DocumentType.TAILORED_RESUME)))
                .thenReturn(2);
        when(aiGateway.complete(eq(principal.getTenantId()), any()))
                .thenReturn(new LlmResponse("Resume body", "grok", 1, 2, "spring-ai-xai"));
        when(documentRepository.save(any(GeneratedDocument.class))).thenAnswer(inv -> inv.getArgument(0));

        DocumentResponse response = service.tailorResume(
                principal,
                new GenerateDocumentRequest(profileId, null, "profile", "job", null));

        assertEquals(DocumentStatus.DRAFT, response.status());
        assertEquals(3, response.version());
        assertEquals("Resume body", response.content());
    }

    @Test
    void acceptRejectsDiscarded() {
        UUID id = UUID.randomUUID();
        GeneratedDocument document = new GeneratedDocument(
                id,
                principal.getTenantId(),
                UUID.randomUUID(),
                principal.getUserId(),
                null,
                DocumentType.COVER_LETTER,
                "c",
                1,
                "m");
        document.discard();
        when(documentRepository.findByIdAndTenantIdAndUserIdAndDeletedAtIsNull(
                        id, principal.getTenantId(), principal.getUserId()))
                .thenReturn(Optional.of(document));

        assertThrows(ApiException.class, () -> service.accept(principal, id));
    }
}
