package com.aijobhunter.resumeparser.application.service;

import com.aijobhunter.common.error.ApiException;
import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.resumeparser.application.dto.ResumeParserDtos.ParseResponse;
import com.aijobhunter.resumeparser.application.mapper.ResumeParseMapper;
import com.aijobhunter.resumeparser.application.pipeline.ResumeParsingPipeline;
import com.aijobhunter.resumeparser.application.port.DocumentContentPort;
import com.aijobhunter.resumeparser.application.port.ProfileSyncPort;
import com.aijobhunter.resumeparser.application.port.ResumeParseRepositoryPort;
import com.aijobhunter.resumeparser.domain.model.ParseStatus;
import com.aijobhunter.resumeparser.domain.model.ResumeParseRecord;
import com.aijobhunter.resumeparser.domain.model.ResumeParseResult;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ResumeParserApplicationService {

    private final DocumentContentPort documentContentPort;
    private final ResumeParsingPipeline pipeline;
    private final ResumeParseRepositoryPort repository;
    private final ProfileSyncPort profileSyncPort;
    private final ResumeParseMapper mapper;

    public ResumeParserApplicationService(
            DocumentContentPort documentContentPort,
            ResumeParsingPipeline pipeline,
            ResumeParseRepositoryPort repository,
            ProfileSyncPort profileSyncPort,
            ResumeParseMapper mapper) {
        this.documentContentPort = documentContentPort;
        this.pipeline = pipeline;
        this.repository = repository;
        this.profileSyncPort = profileSyncPort;
        this.mapper = mapper;
    }

    @Transactional
    public ParseResponse parseDocument(UserPrincipal principal, UUID documentId, boolean syncProfile) {
        var content = documentContentPort.load(principal, documentId);
        try {
            byte[] bytes = content.contentStream().readAllBytes();
            ResumeParseResult result =
                    pipeline.parse(documentId, content.contentType(), content.extension(), bytes);

            UUID parseId = UUID.randomUUID();
            long durationMs = result.parsingMetadata().get("durationMs") instanceof Number n
                    ? n.longValue()
                    : 0L;
            int rawLen = result.parsingMetadata().get("rawTextLength") instanceof Number n
                    ? n.intValue()
                    : 0;
            String adapter = String.valueOf(result.parsingMetadata().getOrDefault("parserAdapter", "unknown"));

            ResumeParseRecord record = new ResumeParseRecord(
                    parseId,
                    principal.getTenantId(),
                    principal.getUserId(),
                    documentId,
                    result.status(),
                    content.contentType(),
                    adapter,
                    result.confidenceScore(),
                    rawLen,
                    durationMs,
                    mapper.toJson(result.warnings()),
                    mapper.toJson(result.parsingMetadata()),
                    mapper.toJson(mapper.toDto(result.resume())));

            UUID profileId = null;
            if (syncProfile && result.status() != ParseStatus.FAILED) {
                profileId = profileSyncPort
                        .syncToProfile(principal, result.resume(), documentId)
                        .orElse(null);
                record.setProfileId(profileId);
            }

            repository.save(record);
            return mapper.toResponse(
                    ResumeParseResult.builder(documentId)
                            .parseId(parseId)
                            .status(result.status())
                            .resume(result.resume())
                            .confidenceScore(result.confidenceScore())
                            .warnings(result.warnings())
                            .meta("parserAdapter", adapter)
                            .meta("contentType", content.contentType())
                            .meta("extension", content.extension())
                            .meta("rawTextLength", rawLen)
                            .meta("durationMs", durationMs)
                            .meta("sectionCount", result.parsingMetadata().get("sectionCount"))
                            .meta("byteLength", bytes.length)
                            .completedAt(result.completedAt())
                            .build(),
                    profileId);
        } catch (ApiException ex) {
            throw ex;
        } catch (Exception ex) {
            throw ApiException.badRequest("Failed to parse document: " + ex.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public ParseResponse get(UserPrincipal principal, UUID parseId) {
        ResumeParseRecord record = repository
                .findByIdAndTenant(parseId, principal.getTenantId())
                .orElseThrow(() -> ApiException.notFound("Parse result not found: " + parseId));

        boolean elevated = principal.getRoles().contains("ORG_OWNER")
                || principal.getRoles().contains("ORG_ADMIN")
                || principal.getRoles().contains("RECRUITER")
                || principal.getRoles().contains("PLATFORM_ADMIN");
        if (!elevated && !record.getOwnerUserId().equals(principal.getUserId())) {
            throw ApiException.forbidden("Not allowed to access another user's parse result");
        }

        var resumeDto = mapper.resumeFromJson(record.getResultJson());
        return new ParseResponse(
                record.getId(),
                record.getDocumentId(),
                record.getStatus(),
                record.getConfidenceScore(),
                mapper.warningsFromJson(record.getWarningsJson()),
                mapper.mapFromJson(record.getMetadataJson()),
                resumeDto,
                record.getProfileId(),
                record.getCreatedAt());
    }
}
