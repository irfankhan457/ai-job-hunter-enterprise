package com.aijobhunter.coverletterintelligence.application.mapper;

import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.ATSReviewResponse;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.ExportMetadataResponse;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.FinalVersionResponse;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.GeneratedCoverLetterResponse;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.GenerationSummaryResponse;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.OptimizationHistoryResponse;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.OptimizationResponse;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.OptimizationSuggestionResponse;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.QualityScoreResponse;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.ReviewFindingResponse;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.ReviewResponse;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.TemplateResponse;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.VersionComparisonResponse;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.VersionResponse;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.WorkspaceResponse;
import com.aijobhunter.coverletterintelligence.application.dto.CoverLetterDtos.WorkspaceSummaryResponse;
import com.aijobhunter.coverletterintelligence.application.pipeline.CoverLetterOptimizationResult;
import com.aijobhunter.coverletterintelligence.application.pipeline.CoverLetterOptimizationResult.OptimizationSuggestion;
import com.aijobhunter.coverletterintelligence.application.pipeline.CoverLetterOptimizationResult.QualityScores;
import com.aijobhunter.coverletterintelligence.application.pipeline.CoverLetterOptimizationResult.VersionComparison;
import com.aijobhunter.coverletterintelligence.application.pipeline.CoverLetterReviewResult;
import com.aijobhunter.coverletterintelligence.application.pipeline.CoverLetterReviewResult.ReviewFinding;
import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterAtsEvaluation;
import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterGeneration;
import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterOptimization;
import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterReview;
import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterTemplate;
import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterVersion;
import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterWorkspace;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class CoverLetterMapper {

    private static final String TEMPLATE_ID_KEY = "templateId";

    private final ObjectMapper objectMapper;

    public CoverLetterMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public WorkspaceResponse toWorkspaceResponse(
            CoverLetterWorkspace ws,
            int versionCount,
            String profileDisplayName,
            String jobTitle,
            String companyName) {
        return new WorkspaceResponse(
                ws.getId(),
                ws.getProfileId(),
                ws.getJobId(),
                ws.getCompanyId(),
                ws.getApplicationId(),
                ws.getTitle(),
                ws.getStatus(),
                ws.getTone(),
                ws.getLanguage(),
                ws.getTargetLength(),
                ws.getStructurePrefsJson(),
                readTemplateId(ws.getStructurePrefsJson()),
                ws.getActiveVersionId(),
                ws.getLatestVersionNumber(),
                versionCount,
                profileDisplayName,
                jobTitle,
                companyName,
                ws.getCreatedAt(),
                ws.getUpdatedAt());
    }

    public WorkspaceSummaryResponse toSummary(CoverLetterWorkspace ws) {
        return new WorkspaceSummaryResponse(
                ws.getId(),
                ws.getProfileId(),
                ws.getJobId(),
                ws.getTitle(),
                ws.getStatus(),
                ws.getTone(),
                ws.getLanguage(),
                ws.getLatestVersionNumber(),
                ws.getUpdatedAt());
    }

    public VersionResponse toVersionResponse(CoverLetterVersion v) {
        return new VersionResponse(
                v.getId(),
                v.getWorkspaceId(),
                v.getVersionNumber(),
                v.getBody(),
                v.getBodyMarkdown(),
                v.getTone(),
                v.getLanguage(),
                v.getSource(),
                v.getAlignmentScore(),
                v.getGenerationId(),
                v.getParentVersionId(),
                v.getGeneratedAt(),
                v.getCreatedAt());
    }

    public TemplateResponse toTemplateResponse(CoverLetterTemplate t) {
        return new TemplateResponse(
                t.getId(),
                t.getName(),
                t.getTemplateType(),
                t.getBodyTemplate(),
                t.getDefaultTone(),
                t.getDefaultLanguage(),
                t.isSystemTemplate(),
                t.getUpdatedAt());
    }

    public GenerationSummaryResponse toGenerationSummary(CoverLetterGeneration g, Double confidence) {
        if (g == null) {
            return null;
        }
        return new GenerationSummaryResponse(
                g.getId(),
                g.getStatus() == null ? null : g.getStatus().name(),
                g.getPromptName(),
                g.getPromptVersion(),
                g.getProviderId(),
                g.getRequestId(),
                g.getTokensUsed(),
                confidence,
                g.getStartedAt(),
                g.getCompletedAt(),
                g.getCompletedAt() != null ? g.getCompletedAt() : g.getStartedAt());
    }

    public GeneratedCoverLetterResponse toGeneratedResponse(
            CoverLetterVersion v, CoverLetterGeneration generation, String mode) {
        Double confidence = v.getAlignmentScore();
        return new GeneratedCoverLetterResponse(
                v.getId(),
                v.getWorkspaceId(),
                v.getVersionNumber(),
                v.getBody(),
                v.getBodyMarkdown(),
                v.getTone(),
                v.getLanguage(),
                v.getSource(),
                v.getAlignmentScore(),
                v.getGenerationId(),
                v.getParentVersionId(),
                v.getGeneratedAt(),
                v.getCreatedAt(),
                mode,
                toGenerationSummary(generation, confidence));
    }

    public QualityScoreResponse toQualityScoreResponse(
            UUID workspaceId, UUID versionId, QualityScores scores, Instant analyzedAt) {
        return new QualityScoreResponse(
                workspaceId,
                versionId,
                scores.overallQuality(),
                scores.jobAlignment(),
                scores.companyAlignment(),
                scores.skillCoverage(),
                scores.keywordCoverage(),
                scores.atsCompatibility(),
                scores.readability(),
                scores.professionalTone(),
                scores.lengthScore(),
                scores.grammarConfidence(),
                analyzedAt);
    }

    public QualityScoreResponse toQualityScoreResponse(CoverLetterOptimization opt) {
        return new QualityScoreResponse(
                opt.getWorkspaceId(),
                opt.getSourceVersionId(),
                opt.getOverallQuality(),
                nz(opt.getJobAlignment()),
                nz(opt.getCompanyAlignment()),
                nz(opt.getSkillCoverage()),
                nz(opt.getKeywordCoverage()),
                nz(opt.getAtsCompatibility()),
                nz(opt.getReadability()),
                nz(opt.getProfessionalTone()),
                nz(opt.getLengthScore()),
                nz(opt.getGrammarConfidence()),
                opt.getCreatedAt());
    }

    public VersionComparisonResponse toComparisonResponse(
            VersionComparison comparison, UUID baseVersionId, UUID targetVersionId) {
        if (comparison == null) {
            return null;
        }
        return new VersionComparisonResponse(
                comparison.baseLabel(),
                comparison.targetLabel(),
                comparison.baseSource(),
                comparison.targetSource(),
                baseVersionId,
                targetVersionId,
                comparison.addedSections(),
                comparison.removedSections(),
                comparison.changedParagraphs(),
                comparison.improvementScore(),
                comparison.qualityDelta());
    }

    public VersionComparisonResponse toComparisonResponse(CoverLetterOptimization opt) {
        VersionComparison comparison = readComparison(opt.getComparisonJson());
        if (comparison == null) {
            return null;
        }
        return toComparisonResponse(comparison, opt.getCompareVersionId(), opt.getSourceVersionId());
    }

    public List<OptimizationSuggestionResponse> toSuggestionResponses(List<OptimizationSuggestion> suggestions) {
        if (suggestions == null) {
            return List.of();
        }
        return suggestions.stream()
                .map(s -> new OptimizationSuggestionResponse(
                        s.code(), s.category(), s.message(), s.severity(), s.priority()))
                .toList();
    }

    public List<OptimizationSuggestionResponse> toSuggestionResponses(CoverLetterOptimization opt) {
        return toSuggestionResponses(readSuggestions(opt.getSuggestionsJson()));
    }

    public OptimizationResponse toOptimizationResponse(
            CoverLetterOptimization opt, CoverLetterOptimizationResult result) {
        QualityScoreResponse quality = result != null
                ? toQualityScoreResponse(
                        opt.getWorkspaceId(),
                        opt.getSourceVersionId(),
                        result.scores(),
                        result.analyzedAt())
                : toQualityScoreResponse(opt);
        List<OptimizationSuggestionResponse> suggestions = result != null
                ? toSuggestionResponses(result.suggestions())
                : toSuggestionResponses(opt);
        VersionComparisonResponse comparison = result != null
                ? toComparisonResponse(
                        result.comparison(), opt.getCompareVersionId(), opt.getSourceVersionId())
                : toComparisonResponse(opt);
        return new OptimizationResponse(
                opt.getId(),
                opt.getWorkspaceId(),
                opt.getSourceVersionId(),
                opt.getResultVersionId(),
                opt.getCompareVersionId(),
                quality,
                suggestions,
                comparison,
                opt.getMode(),
                opt.getPromptName(),
                opt.getPromptVersion(),
                opt.getProviderId(),
                opt.getRequestId(),
                opt.getTokensUsed(),
                opt.getConfidence(),
                opt.getCreatedAt());
    }

    public OptimizationHistoryResponse toHistoryResponse(UUID workspaceId, List<CoverLetterOptimization> items) {
        List<OptimizationResponse> mapped =
                items == null ? List.of() : items.stream().map(o -> toOptimizationResponse(o, null)).toList();
        return new OptimizationHistoryResponse(workspaceId, mapped.size(), mapped);
    }

    public String writeJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception e) {
            return "[]";
        }
    }

    public List<ReviewFindingResponse> toFindingResponses(List<ReviewFinding> findings) {
        if (findings == null) {
            return List.of();
        }
        return findings.stream()
                .map(f -> new ReviewFindingResponse(f.code(), f.category(), f.message(), f.severity()))
                .toList();
    }

    public ReviewResponse toReviewResponse(CoverLetterReview review, CoverLetterReviewResult result) {
        List<ReviewFindingResponse> findings = result != null
                ? toFindingResponses(result.findings())
                : toFindingResponses(readFindings(review.getFindingsJson()));
        Map<String, Double> dimensions = result != null
                ? result.dimensionScores()
                : readDoubleMap(review.getScoresJson());
        String summary = result != null ? result.summary() : null;
        String explanation = result != null ? result.aiExplanation() : null;
        return new ReviewResponse(
                review.getId(),
                review.getWorkspaceId(),
                review.getVersionId(),
                review.getReviewType() == null ? null : review.getReviewType().name(),
                review.getDecision() == null ? null : review.getDecision().name(),
                review.getRating(),
                review.getComment(),
                findings,
                dimensions,
                summary,
                result != null ? result.mode() : null,
                explanation,
                review.getPromptName(),
                review.getPromptVersion(),
                review.getProviderId(),
                review.getRequestId(),
                review.getTokensUsed(),
                review.getConfidence(),
                review.getCreatedAt());
    }

    public ATSReviewResponse toAtsResponse(CoverLetterAtsEvaluation eval) {
        return new ATSReviewResponse(
                eval.getId(),
                eval.getWorkspaceId(),
                eval.getVersionId(),
                eval.getOverallAtsScore(),
                nz(eval.getKeywordDensity()),
                nz(eval.getSectionCompleteness()),
                nz(eval.getFormattingQuality()),
                nz(eval.getReadability()),
                nz(eval.getLengthScore()),
                nz(eval.getActionVerbsScore()),
                nz(eval.getDuplicateWordingScore()),
                nz(eval.getJobAlignment()),
                nz(eval.getCompanyAlignment()),
                nz(eval.getGrammarScore()),
                nz(eval.getToneScore()),
                readStringList(eval.getMissingKeywordsJson()),
                eval.getAiExplanation(),
                eval.getPromptName(),
                eval.getPromptVersion(),
                eval.getProviderId(),
                eval.getRequestId(),
                eval.getCreatedAt());
    }

    public FinalVersionResponse toFinalVersionResponse(CoverLetterWorkspace ws, CoverLetterVersion version) {
        return new FinalVersionResponse(
                ws.getId(),
                version.getId(),
                version.getVersionNumber(),
                version.getBody(),
                version.getSource(),
                ws.getStatus(),
                ws.getApprovedBy(),
                ws.getApprovedAt(),
                ws.getApprovalReason(),
                version.getGeneratedAt());
    }

    public ExportMetadataResponse toExportMetadata(
            CoverLetterWorkspace ws,
            CoverLetterVersion version,
            String templateName,
            UUID templateId) {
        String base = sanitizeFilename(ws.getTitle()) + "_v" + version.getVersionNumber();
        String checksum = checksum(version.getBody() + "|" + version.getId() + "|" + version.getVersionNumber());
        return new ExportMetadataResponse(
                ws.getId(),
                version.getId(),
                version.getVersionNumber(),
                base + ".pdf",
                base + ".docx",
                templateName,
                templateId,
                version.getGeneratedAt() != null ? version.getGeneratedAt() : version.getCreatedAt(),
                checksum,
                version.getTone() == null ? null : version.getTone().name(),
                version.getLanguage() == null ? null : version.getLanguage().name(),
                ws.getStatus());
    }

    public String checksum(String payload) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest((payload == null ? "" : payload).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (Exception e) {
            return "unavailable";
        }
    }

    private static String sanitizeFilename(String title) {
        if (title == null || title.isBlank()) {
            return "cover-letter";
        }
        String cleaned = title.trim().replaceAll("[^A-Za-z0-9._-]+", "_");
        return cleaned.length() > 80 ? cleaned.substring(0, 80) : cleaned;
    }

    private List<ReviewFinding> readFindings(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            List<ReviewFinding> list = objectMapper.readValue(json, new TypeReference<>() {});
            return list == null ? List.of() : list;
        } catch (Exception e) {
            return List.of();
        }
    }

    private Map<String, Double> readDoubleMap(String json) {
        if (json == null || json.isBlank()) {
            return Map.of();
        }
        try {
            Map<String, Double> map = objectMapper.readValue(json, new TypeReference<>() {});
            return map == null ? Map.of() : Map.copyOf(map);
        } catch (Exception e) {
            return Map.of();
        }
    }

    private List<String> readStringList(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            List<String> list = objectMapper.readValue(json, new TypeReference<>() {});
            return list == null ? List.of() : List.copyOf(list);
        } catch (Exception e) {
            return List.of();
        }
    }

    private List<OptimizationSuggestion> readSuggestions(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            List<OptimizationSuggestion> list =
                    objectMapper.readValue(json, new TypeReference<List<OptimizationSuggestion>>() {});
            return list == null ? List.of() : list;
        } catch (Exception e) {
            return List.of();
        }
    }

    private VersionComparison readComparison(String json) {
        if (json == null || json.isBlank()) {
            return null;
        }
        try {
            return objectMapper.readValue(json, VersionComparison.class);
        } catch (Exception e) {
            return null;
        }
    }

    private static double nz(Double v) {
        return v == null ? 0.0 : v;
    }

    public UUID readTemplateId(String structurePrefsJson) {
        Map<String, Object> map = readPrefsMap(structurePrefsJson);
        Object raw = map.get(TEMPLATE_ID_KEY);
        if (raw == null) {
            return null;
        }
        try {
            return UUID.fromString(raw.toString());
        } catch (Exception e) {
            return null;
        }
    }

    public String mergeTemplateId(String existingStructurePrefsJson, UUID templateId) {
        Map<String, Object> map = new LinkedHashMap<>(readPrefsMap(existingStructurePrefsJson));
        if (templateId == null) {
            map.remove(TEMPLATE_ID_KEY);
        } else {
            map.put(TEMPLATE_ID_KEY, templateId.toString());
        }
        try {
            return objectMapper.writeValueAsString(map);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to serialize structure prefs", e);
        }
    }

    private Map<String, Object> readPrefsMap(String json) {
        if (json == null || json.isBlank()) {
            return new LinkedHashMap<>();
        }
        try {
            Map<String, Object> map = objectMapper.readValue(json, new TypeReference<>() {});
            return map == null ? new LinkedHashMap<>() : new LinkedHashMap<>(map);
        } catch (Exception e) {
            return new LinkedHashMap<>();
        }
    }
}
