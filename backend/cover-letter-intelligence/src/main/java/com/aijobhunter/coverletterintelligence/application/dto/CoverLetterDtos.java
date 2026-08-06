package com.aijobhunter.coverletterintelligence.application.dto;

import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterStatus;
import com.aijobhunter.coverletterintelligence.domain.model.Language;
import com.aijobhunter.coverletterintelligence.domain.model.TemplateType;
import com.aijobhunter.coverletterintelligence.domain.model.Tone;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class CoverLetterDtos {

    private CoverLetterDtos() {
    }

    public record CreateWorkspaceRequest(
            @NotNull UUID profileId,
            @NotNull UUID jobId,
            UUID companyId,
            UUID applicationId,
            @NotBlank @Size(max = 300) String title,
            Tone tone,
            Language language,
            @Size(max = 32) String targetLength,
            @Size(max = 8000) String structurePrefsJson,
            UUID templateId) {
    }

    public record UpdateWorkspaceRequest(
            @Size(max = 300) String title,
            UUID companyId,
            UUID applicationId,
            Tone tone,
            Language language,
            @Size(max = 32) String targetLength,
            @Size(max = 8000) String structurePrefsJson,
            UUID templateId) {
    }

    public record WorkspaceResponse(
            UUID id,
            UUID profileId,
            UUID jobId,
            UUID companyId,
            UUID applicationId,
            String title,
            CoverLetterStatus status,
            Tone tone,
            Language language,
            String targetLength,
            String structurePrefsJson,
            UUID templateId,
            UUID activeVersionId,
            int latestVersionNumber,
            int versionCount,
            String profileDisplayName,
            String jobTitle,
            String companyName,
            Instant createdAt,
            Instant updatedAt) {
    }

    public record WorkspaceSummaryResponse(
            UUID id,
            UUID profileId,
            UUID jobId,
            String title,
            CoverLetterStatus status,
            Tone tone,
            Language language,
            int latestVersionNumber,
            Instant updatedAt) {
    }

    public record VersionResponse(
            UUID id,
            UUID workspaceId,
            int versionNumber,
            String body,
            String bodyMarkdown,
            Tone tone,
            Language language,
            String source,
            Double alignmentScore,
            UUID generationId,
            UUID parentVersionId,
            Instant generatedAt,
            Instant createdAt) {
    }

    public record TemplateResponse(
            UUID id,
            String name,
            TemplateType templateType,
            String bodyTemplate,
            Tone defaultTone,
            Language defaultLanguage,
            boolean systemTemplate,
            Instant updatedAt) {
    }

    public record DashboardResponse(
            int workspaceCount,
            int activeWorkspaceCount,
            int draftWorkspaceCount,
            int archivedWorkspaceCount,
            long totalVersions,
            int templateCount,
            String profileDisplayName,
            long activeJobsReferenced,
            List<WorkspaceSummaryResponse> recentWorkspaces) {
    }

    public record GenerateCoverLetterRequest(
            UUID templateId,
            Tone tone,
            Language language,
            @Size(max = 2000) String focusNotes,
            Boolean force) {
    }

    public record GenerationSummaryResponse(
            UUID generationId,
            String status,
            String promptName,
            String promptVersion,
            String providerId,
            String requestId,
            Integer tokensUsed,
            Double confidence,
            Instant startedAt,
            Instant completedAt,
            Instant generatedAt) {
    }

    public record GeneratedCoverLetterResponse(
            UUID versionId,
            UUID workspaceId,
            int versionNumber,
            String body,
            String bodyMarkdown,
            Tone tone,
            Language language,
            String source,
            Double alignmentScore,
            UUID generationId,
            UUID parentVersionId,
            Instant generatedAt,
            Instant createdAt,
            String mode,
            GenerationSummaryResponse generation) {
    }

    public record OptimizeCoverLetterRequest(
            UUID versionId,
            UUID compareVersionId,
            @Size(max = 2000) String focusNotes,
            Boolean applyWording,
            Boolean forceFullRegenerate) {
    }

    public record QualityScoreResponse(
            UUID workspaceId,
            UUID versionId,
            double overallQuality,
            double jobAlignment,
            double companyAlignment,
            double skillCoverage,
            double keywordCoverage,
            double atsCompatibility,
            double readability,
            double professionalTone,
            double lengthScore,
            double grammarConfidence,
            Instant analyzedAt) {
    }

    public record VersionComparisonResponse(
            String baseLabel,
            String targetLabel,
            String baseSource,
            String targetSource,
            UUID baseVersionId,
            UUID targetVersionId,
            List<String> addedSections,
            List<String> removedSections,
            List<String> changedParagraphs,
            double improvementScore,
            double qualityDelta) {
    }

    public record OptimizationSuggestionResponse(
            String code, String category, String message, String severity, int priority) {
    }

    public record OptimizationResponse(
            UUID optimizationId,
            UUID workspaceId,
            UUID sourceVersionId,
            UUID resultVersionId,
            UUID compareVersionId,
            QualityScoreResponse quality,
            List<OptimizationSuggestionResponse> suggestions,
            VersionComparisonResponse comparison,
            String mode,
            String promptName,
            String promptVersion,
            String providerId,
            String requestId,
            Integer tokensUsed,
            Double confidence,
            Instant createdAt) {
    }

    public record OptimizationHistoryResponse(
            UUID workspaceId, int count, List<OptimizationResponse> items) {
    }

    public record ReviewRequest(
            UUID versionId,
            String reviewType,
            String decision,
            Integer rating,
            @Size(max = 4000) String comment,
            Boolean includeAiExplanation) {
    }

    public record ReviewFindingResponse(String code, String category, String message, String severity) {
    }

    public record ReviewResponse(
            UUID reviewId,
            UUID workspaceId,
            UUID versionId,
            String reviewType,
            String decision,
            Integer rating,
            String comment,
            List<ReviewFindingResponse> findings,
            Map<String, Double> dimensionScores,
            String summary,
            String mode,
            String aiExplanation,
            String promptName,
            String promptVersion,
            String providerId,
            String requestId,
            Integer tokensUsed,
            Double confidence,
            Instant createdAt) {
    }

    public record ATSReviewResponse(
            UUID evaluationId,
            UUID workspaceId,
            UUID versionId,
            double overallAtsScore,
            double keywordDensity,
            double sectionCompleteness,
            double formattingQuality,
            double readability,
            double lengthScore,
            double actionVerbsScore,
            double duplicateWordingScore,
            double jobAlignment,
            double companyAlignment,
            double grammarScore,
            double toneScore,
            List<String> missingKeywords,
            String aiExplanation,
            String promptName,
            String promptVersion,
            String providerId,
            String requestId,
            Instant createdAt) {
    }

    public record ApprovalRequest(
            UUID versionId,
            @Size(max = 2000) String reason,
            Integer rating,
            @Size(max = 4000) String comment) {
    }

    public record FinalVersionResponse(
            UUID workspaceId,
            UUID finalVersionId,
            int versionNumber,
            String body,
            String source,
            CoverLetterStatus status,
            UUID approvedBy,
            Instant approvedAt,
            String approvalReason,
            Instant generatedAt) {
    }

    public record ExportMetadataResponse(
            UUID workspaceId,
            UUID versionId,
            int versionNumber,
            String pdfFilename,
            String docxFilename,
            String templateName,
            UUID templateId,
            Instant generatedAt,
            String exportChecksum,
            String tone,
            String language,
            CoverLetterStatus status) {
    }
}
