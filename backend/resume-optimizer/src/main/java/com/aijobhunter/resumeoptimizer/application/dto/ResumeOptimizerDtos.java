package com.aijobhunter.resumeoptimizer.application.dto;

import com.aijobhunter.resumeoptimizer.domain.model.ExportFormat;
import com.aijobhunter.resumeoptimizer.domain.model.OptimizationStatus;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class ResumeOptimizerDtos {

    private ResumeOptimizerDtos() {
    }

    public record OptimizeRequest(ExportFormat exportFormat, UUID parentOptimizationId) {
    }

    public record ExperienceBulletDto(String title, String company, String enhancedBullets) {
    }

    public record OptimizedResumeDto(
            String displayName,
            String headline,
            String summary,
            String email,
            String phone,
            String location,
            List<String> skills,
            List<ExperienceBulletDto> experiences,
            List<String> achievements,
            List<String> atsKeywords) {
    }

    public record ChangeItemDto(String section, String changeType, String before, String after, String rationale) {
    }

    public record ChangeReportDto(List<ChangeItemDto> changes) {
    }

    public record OptimizationScoreDto(
            double scoreBefore,
            double scoreAfter,
            double scoreDelta,
            double keywordCoverageBefore,
            double keywordCoverageAfter) {
    }

    public record OptimizationResponse(
            UUID optimizationId,
            UUID profileId,
            UUID jobId,
            int versionNumber,
            UUID parentOptimizationId,
            OptimizationStatus status,
            boolean rolledBack,
            OptimizationScoreDto scores,
            OptimizedResumeDto originalSnapshot,
            OptimizedResumeDto optimizedResume,
            ChangeReportDto changeReport,
            List<String> missingKeywords,
            List<String> recommendations,
            String explanation,
            String promptName,
            String promptVersion,
            String aiProvider,
            ExportFormat exportFormat,
            String exportPayload,
            Map<String, Object> metrics,
            List<String> auditTrail,
            long durationMs,
            Instant createdAt) {
    }

    public record HistoryItemDto(
            UUID optimizationId,
            UUID profileId,
            UUID jobId,
            int versionNumber,
            OptimizationStatus status,
            boolean rolledBack,
            double scoreBefore,
            double scoreAfter,
            double scoreDelta,
            Instant createdAt) {
    }

    public record HistoryResponse(UUID profileId, int count, List<HistoryItemDto> items) {
    }
}
