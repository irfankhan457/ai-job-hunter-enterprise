package com.aijobhunter.ai.service;

import com.aijobhunter.ai.domain.DocumentStatus;
import com.aijobhunter.ai.domain.DocumentType;
import com.aijobhunter.ai.domain.GeneratedDocument;
import com.aijobhunter.ai.gateway.AiGateway;
import com.aijobhunter.ai.gateway.LlmRequest;
import com.aijobhunter.ai.gateway.LlmResponse;
import com.aijobhunter.ai.prompt.PromptTemplates;
import com.aijobhunter.ai.repo.GeneratedDocumentRepository;
import com.aijobhunter.ai.web.dto.AiDtos.DocumentResponse;
import com.aijobhunter.ai.web.dto.AiDtos.GenerateDocumentRequest;
import com.aijobhunter.common.error.ApiException;
import com.aijobhunter.common.security.UserPrincipal;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DocumentGenerationService {

    private final AiGateway aiGateway;
    private final GeneratedDocumentRepository documentRepository;

    public DocumentGenerationService(AiGateway aiGateway, GeneratedDocumentRepository documentRepository) {
        this.aiGateway = aiGateway;
        this.documentRepository = documentRepository;
    }

    @Transactional
    public DocumentResponse tailorResume(UserPrincipal principal, GenerateDocumentRequest request) {
        return generate(principal, request, DocumentType.TAILORED_RESUME, PromptTemplates.RESUME_TAILOR_SYSTEM, "resume_tailor");
    }

    @Transactional
    public DocumentResponse coverLetter(UserPrincipal principal, GenerateDocumentRequest request) {
        return generate(principal, request, DocumentType.COVER_LETTER, PromptTemplates.COVER_LETTER_SYSTEM, "cover_letter");
    }

    @Transactional(readOnly = true)
    public List<DocumentResponse> listMine(UserPrincipal principal) {
        return documentRepository
                .findByTenantIdAndUserIdAndDeletedAtIsNullOrderByCreatedAtDesc(
                        principal.getTenantId(), principal.getUserId())
                .stream()
                .map(DocumentResponse::from)
                .toList();
    }

    @Transactional
    public DocumentResponse accept(UserPrincipal principal, UUID documentId) {
        GeneratedDocument document = documentRepository
                .findByIdAndTenantIdAndUserIdAndDeletedAtIsNull(
                        documentId, principal.getTenantId(), principal.getUserId())
                .orElseThrow(() -> ApiException.notFound("Document not found"));
        if (document.getStatus() == DocumentStatus.DISCARDED) {
            throw ApiException.badRequest("Cannot accept a discarded document");
        }
        document.accept();
        return DocumentResponse.from(document);
    }

    @Transactional
    public DocumentResponse discard(UserPrincipal principal, UUID documentId) {
        GeneratedDocument document = documentRepository
                .findByIdAndTenantIdAndUserIdAndDeletedAtIsNull(
                        documentId, principal.getTenantId(), principal.getUserId())
                .orElseThrow(() -> ApiException.notFound("Document not found"));
        document.discard();
        return DocumentResponse.from(document);
    }

    public String explainMatch(UUID tenantId, String profileSummary, String jobSummary, double score) {
        String userPrompt = """
                Match score: %.1f/100

                Candidate:
                %s

                Job:
                %s
                """.formatted(score, profileSummary, jobSummary);
        LlmResponse response = aiGateway.complete(
                tenantId,
                LlmRequest.of("match_explanation", PromptTemplates.MATCH_EXPLANATION_SYSTEM, userPrompt));
        return response.content();
    }

    private DocumentResponse generate(
            UserPrincipal principal,
            GenerateDocumentRequest request,
            DocumentType type,
            String systemPrompt,
            String feature) {
        String userPrompt = """
                Candidate profile:
                %s

                Target job:
                %s

                Extra instructions:
                %s
                """.formatted(
                request.profileContext(),
                request.jobContext(),
                request.instructions() == null ? "None" : request.instructions());

        LlmResponse response = aiGateway.complete(
                principal.getTenantId(), LlmRequest.of(feature, systemPrompt, userPrompt));

        int nextVersion = (request.jobId() == null
                        ? documentRepository.findMaxVersionWithoutJob(
                                principal.getTenantId(), request.profileId(), type)
                        : documentRepository.findMaxVersionForJob(
                                principal.getTenantId(), request.profileId(), type, request.jobId()))
                + 1;

        GeneratedDocument document = new GeneratedDocument(
                UUID.randomUUID(),
                principal.getTenantId(),
                request.profileId(),
                principal.getUserId(),
                request.jobId(),
                type,
                response.content(),
                nextVersion,
                response.model());
        return DocumentResponse.from(documentRepository.save(document));
    }
}
