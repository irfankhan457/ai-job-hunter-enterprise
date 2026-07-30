package com.aijobhunter.resumeoptimizer.application.mapper;

import com.aijobhunter.resumeoptimizer.application.dto.ResumeOptimizerDtos.ChangeItemDto;
import com.aijobhunter.resumeoptimizer.application.dto.ResumeOptimizerDtos.ChangeReportDto;
import com.aijobhunter.resumeoptimizer.application.dto.ResumeOptimizerDtos.ExperienceBulletDto;
import com.aijobhunter.resumeoptimizer.application.dto.ResumeOptimizerDtos.HistoryItemDto;
import com.aijobhunter.resumeoptimizer.application.dto.ResumeOptimizerDtos.HistoryResponse;
import com.aijobhunter.resumeoptimizer.application.dto.ResumeOptimizerDtos.OptimizationResponse;
import com.aijobhunter.resumeoptimizer.application.dto.ResumeOptimizerDtos.OptimizationScoreDto;
import com.aijobhunter.resumeoptimizer.application.dto.ResumeOptimizerDtos.OptimizedResumeDto;
import com.aijobhunter.resumeoptimizer.domain.model.ChangeReport;
import com.aijobhunter.resumeoptimizer.domain.model.ExportFormat;
import com.aijobhunter.resumeoptimizer.domain.model.OptimizedResume;
import com.aijobhunter.resumeoptimizer.domain.model.ResumeOptimizationRecord;
import com.aijobhunter.resumeoptimizer.domain.model.ResumeOptimizationReport;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class ResumeOptimizerMapper {

    private final ObjectMapper objectMapper;

    public ResumeOptimizerMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public OptimizationResponse toResponse(ResumeOptimizationReport r, Instant createdAt) {
        return new OptimizationResponse(
                r.getOptimizationId(),
                r.getProfileId(),
                r.getJobId(),
                r.getVersionNumber(),
                r.getParentOptimizationId(),
                r.getStatus(),
                false,
                new OptimizationScoreDto(
                        r.getScoreBefore(),
                        r.getScoreAfter(),
                        r.scoreDelta(),
                        r.getKeywordCoverageBefore(),
                        r.getKeywordCoverageAfter()),
                toResumeDto(r.getOriginalSnapshot()),
                toResumeDto(r.getOptimizedResume()),
                toChangeReportDto(r.getChangeReport()),
                List.copyOf(r.getMissingKeywords()),
                List.copyOf(r.getRecommendations()),
                r.getExplanation(),
                r.getPromptName(),
                r.getPromptVersion(),
                r.getAiProvider(),
                r.getExportFormat(),
                r.getExportPayload(),
                Map.copyOf(r.getMetrics()),
                List.copyOf(r.getAuditTrail()),
                r.getDurationMs(),
                createdAt);
    }

    public OptimizationResponse fromRecord(ResumeOptimizationRecord record) {
        OptimizedResumeDto original = read(record.getOriginalSnapshotJson(), OptimizedResumeDto.class);
        OptimizedResumeDto optimized = read(record.getOptimizedResumeJson(), OptimizedResumeDto.class);
        ChangeReportDto changes = read(record.getChangeReportJson(), ChangeReportDto.class);
        List<String> recommendations = readList(record.getRecommendationsJson());
        Map<String, Object> metrics = readMap(record.getMetricsJson());
        ExportFormat format = ExportFormat.MARKDOWN;
        if (record.getExportFormat() != null) {
            try {
                format = ExportFormat.valueOf(record.getExportFormat());
            } catch (Exception ignored) {
                // keep default
            }
        }
        return new OptimizationResponse(
                record.getId(),
                record.getProfileId(),
                record.getJobId(),
                record.getVersionNumber(),
                record.getParentOptimizationId(),
                record.getStatus(),
                record.isRolledBack(),
                new OptimizationScoreDto(
                        record.getScoreBefore(),
                        record.getScoreAfter(),
                        record.getScoreDelta(),
                        record.getKeywordCoverageBefore(),
                        record.getKeywordCoverageAfter()),
                original,
                optimized,
                changes == null ? new ChangeReportDto(List.of()) : changes,
                List.of(),
                recommendations,
                record.getExplanation(),
                record.getPromptName(),
                record.getPromptVersion(),
                record.getAiProvider(),
                format,
                record.getExportPayload(),
                metrics,
                List.of(),
                record.getDurationMs(),
                record.getCreatedAt());
    }

    public HistoryResponse toHistory(UUID profileId, List<ResumeOptimizationRecord> records) {
        List<HistoryItemDto> items = records.stream()
                .map(r -> new HistoryItemDto(
                        r.getId(),
                        r.getProfileId(),
                        r.getJobId(),
                        r.getVersionNumber(),
                        r.getStatus(),
                        r.isRolledBack(),
                        r.getScoreBefore(),
                        r.getScoreAfter(),
                        r.getScoreDelta(),
                        r.getCreatedAt()))
                .toList();
        return new HistoryResponse(profileId, items.size(), items);
    }

    public OptimizedResumeDto toResumeDto(OptimizedResume r) {
        if (r == null) {
            return null;
        }
        return new OptimizedResumeDto(
                r.getDisplayName(),
                r.getHeadline(),
                r.getSummary(),
                r.getEmail(),
                r.getPhone(),
                r.getLocation(),
                List.copyOf(r.getSkills()),
                r.getExperiences().stream()
                        .map(e -> new ExperienceBulletDto(e.title(), e.company(), e.enhancedBullets()))
                        .toList(),
                List.copyOf(r.getAchievements()),
                List.copyOf(r.getAtsKeywords()));
    }

    public ChangeReportDto toChangeReportDto(ChangeReport report) {
        if (report == null) {
            return new ChangeReportDto(List.of());
        }
        return new ChangeReportDto(report.getChanges().stream()
                .map(c -> new ChangeItemDto(c.section(), c.changeType(), c.before(), c.after(), c.rationale()))
                .toList());
    }

    public String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception e) {
            return "{}";
        }
    }

    private <T> T read(String json, Class<T> type) {
        if (json == null || json.isBlank()) {
            return null;
        }
        try {
            return objectMapper.readValue(json, type);
        } catch (Exception e) {
            return null;
        }
    }

    private List<String> readList(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (Exception e) {
            return List.of();
        }
    }

    private Map<String, Object> readMap(String json) {
        if (json == null || json.isBlank()) {
            return Map.of();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<LinkedHashMap<String, Object>>() {});
        } catch (Exception e) {
            return Map.of();
        }
    }
}
