package com.aijobhunter.aicareercoach.application.mapper;

import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.CareerActionPlanResponse;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.CareerAnalysisResponse;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.CareerCoachResponse;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.CareerGapDto;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.CareerGoalDto;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.CareerGoalResponse;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.CareerHealthResponse;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.CareerMilestoneDto;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.CareerMilestoneResponse;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.CareerMomentumResponse;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.CareerNextActionDto;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.CareerProgressHistoryResponse;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.CareerRecommendationDto;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.CareerRecommendationResponse;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.CareerRoadmapDto;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.CareerRoadmapResponse;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.CareerStrengthDto;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.CareerWeaknessDto;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.CareerWorkspaceResponse;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.CareerWorkspaceSummaryResponse;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.CoachingTipDto;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.ProgressMetricDto;
import com.aijobhunter.aicareercoach.application.dto.CareerCoachDtos.ProgressSnapshotPoint;
import com.aijobhunter.aicareercoach.application.pipeline.CareerCoachingResult;
import com.aijobhunter.aicareercoach.application.pipeline.CareerCoachingResult.NextActionSeed;
import com.aijobhunter.aicareercoach.application.pipeline.CareerCoachingResult.SkillGap;
import com.aijobhunter.aicareercoach.application.pipeline.CareerProgressSnapshot;
import com.aijobhunter.aicareercoach.application.pipeline.CareerProgressSnapshot.CoachingTip;
import com.aijobhunter.aicareercoach.application.pipeline.CareerRoadmapPlan;
import com.aijobhunter.aicareercoach.application.pipeline.CareerRoadmapPlan.RoadmapPayload;
import com.aijobhunter.aicareercoach.domain.model.CareerActionItem;
import com.aijobhunter.aicareercoach.domain.model.CareerCoachWorkspace;
import com.aijobhunter.aicareercoach.domain.model.CareerGoal;
import com.aijobhunter.aicareercoach.domain.model.CareerMilestone;
import com.aijobhunter.aicareercoach.domain.model.CareerProgress;
import com.aijobhunter.aicareercoach.domain.model.CareerRecommendation;
import com.aijobhunter.aicareercoach.domain.model.CareerRoadmap;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class CareerCoachMapper {

    private final ObjectMapper objectMapper;

    public CareerCoachMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public CareerWorkspaceResponse toWorkspaceResponse(
            CareerCoachWorkspace ws,
            List<CareerGoal> goals,
            CareerRoadmap activeRoadmap,
            List<CareerMilestone> milestones,
            List<CareerRecommendation> recommendations) {
        return new CareerWorkspaceResponse(
                ws.getId(),
                ws.getProfileId(),
                ws.getTitle(),
                ws.getStatus(),
                ws.getHorizon(),
                readStringList(ws.getTargetRolesJson()),
                ws.getPreferencesJson(),
                ws.getOverallProgressPct(),
                goals == null ? List.of() : goals.stream().map(this::toGoalDto).toList(),
                activeRoadmap == null ? null : toRoadmapDto(activeRoadmap),
                milestones == null ? List.of() : milestones.stream().map(this::toMilestoneDto).toList(),
                recommendations == null
                        ? List.of()
                        : recommendations.stream().map(this::toRecommendationDto).toList(),
                ws.getCreatedAt(),
                ws.getUpdatedAt());
    }

    public CareerWorkspaceSummaryResponse toSummary(CareerCoachWorkspace ws, int goalCount) {
        return new CareerWorkspaceSummaryResponse(
                ws.getId(),
                ws.getProfileId(),
                ws.getTitle(),
                ws.getStatus(),
                ws.getHorizon(),
                ws.getOverallProgressPct(),
                goalCount,
                ws.getUpdatedAt());
    }

    public CareerGoalDto toGoalDto(CareerGoal g) {
        return new CareerGoalDto(
                g.getId(),
                g.getWorkspaceId(),
                g.getTitle(),
                g.getDescription(),
                g.getTargetRole(),
                g.getTargetDate(),
                g.getPriority(),
                g.getStatus(),
                g.getSuccessCriteriaJson(),
                g.getCreatedAt(),
                g.getUpdatedAt());
    }

    public CareerRoadmapDto toRoadmapDto(CareerRoadmap r) {
        return new CareerRoadmapDto(
                r.getId(),
                r.getWorkspaceId(),
                r.getTitle(),
                r.getSummary(),
                r.getStatus(),
                r.getVersionNumber(),
                r.getGeneratedAt(),
                r.getCreatedAt(),
                r.getUpdatedAt());
    }

    public CareerMilestoneDto toMilestoneDto(CareerMilestone m) {
        return new CareerMilestoneDto(
                m.getId(),
                m.getRoadmapId(),
                m.getWorkspaceId(),
                m.getTitle(),
                m.getDescription(),
                m.getOrdinal(),
                m.getStatus(),
                m.getTargetDate(),
                m.getCompletedAt(),
                m.getEstHours());
    }

    public CareerRecommendationDto toRecommendationDto(CareerRecommendation r) {
        return new CareerRecommendationDto(
                r.getId(),
                r.getWorkspaceId(),
                r.getCategory(),
                r.getTitle(),
                r.getBody(),
                r.getPriority(),
                r.getStatus(),
                r.getDeepLink(),
                r.getSource(),
                r.getConfidence(),
                r.getGeneratedAt());
    }

    public CareerRecommendationResponse toRecommendationResponse(CareerRecommendation r) {
        return new CareerRecommendationResponse(
                r.getId(),
                r.getWorkspaceId(),
                r.getCategory(),
                r.getTitle(),
                r.getBody(),
                r.getPriority(),
                r.getStatus(),
                r.getDeepLink(),
                r.getSource(),
                r.getConfidence(),
                r.getGeneratedAt());
    }

    public ProgressMetricDto toProgressMetric(CareerProgress p) {
        return new ProgressMetricDto(
                p.getId(), p.getMetricKey(), p.getMetricValue(), p.getUnit(), p.getRecordedAt());
    }

    public CareerAnalysisResponse toAnalysisResponse(
            UUID workspaceId, CareerCoachingResult result, List<CareerRecommendation> persistedRecs) {
        List<CareerRecommendationDto> recDtos = persistedRecs == null || persistedRecs.isEmpty()
                ? result.recommendations().stream()
                        .map(seed -> new CareerRecommendationDto(
                                null,
                                workspaceId,
                                seed.category(),
                                seed.title(),
                                seed.body(),
                                seed.priority(),
                                null,
                                null,
                                "career.coaching.engine",
                                seed.confidence(),
                                result.generatedAt()))
                        .toList()
                : persistedRecs.stream().map(this::toRecommendationDto).toList();

        return new CareerAnalysisResponse(
                workspaceId,
                result.summary(),
                result.strengths().stream()
                        .map(s -> new CareerStrengthDto(s, "deterministic"))
                        .toList(),
                result.weaknesses().stream()
                        .map(w -> new CareerWeaknessDto(w, "deterministic"))
                        .toList(),
                result.skillGaps().stream().map(this::toGapDto).toList(),
                recDtos,
                result.nextActions().stream().map(this::toNextActionDto).toList(),
                result.shortTermGoals(),
                result.longTermGoals(),
                result.confidence(),
                result.generatedAt(),
                result.mode(),
                result.aiExplanation(),
                result.providerId(),
                result.promptName(),
                result.promptVersion(),
                result.requestId(),
                result.tokensUsed());
    }

    public CareerGapDto toGapDto(SkillGap gap) {
        return new CareerGapDto(gap.skill(), gap.reason(), gap.severity());
    }

    public CareerNextActionDto toNextActionDto(NextActionSeed action) {
        return new CareerNextActionDto(action.title(), action.description(), action.priority(), action.ordinal());
    }

    public CareerGoalResponse toGoalResponse(CareerGoal g) {
        return new CareerGoalResponse(
                g.getId(),
                g.getWorkspaceId(),
                g.getTitle(),
                g.getDescription(),
                g.getTargetRole(),
                g.getTargetDate(),
                g.getPriority(),
                g.getStatus(),
                g.getSuccessCriteriaJson(),
                g.getCreatedAt(),
                g.getUpdatedAt());
    }

    public CareerMilestoneResponse toMilestoneResponse(CareerMilestone m, String category) {
        return new CareerMilestoneResponse(
                m.getId(),
                m.getRoadmapId(),
                m.getWorkspaceId(),
                m.getTitle(),
                m.getDescription(),
                m.getOrdinal(),
                m.getStatus(),
                m.getTargetDate(),
                m.getCompletedAt(),
                m.getEstHours(),
                category);
    }

    public CareerRoadmapResponse toRoadmapResponse(CareerRoadmap roadmap, List<CareerMilestone> milestones) {
        RoadmapPayload payload = readRoadmapPayload(roadmap.getSummary());
        String humanSummary = payload != null && payload.humanSummary() != null
                ? payload.humanSummary()
                : roadmap.getSummary();
        List<CareerMilestoneResponse> ms = milestones == null
                ? List.of()
                : milestones.stream()
                        .sorted(Comparator.comparingInt(CareerMilestone::getOrdinal))
                        .map(m -> toMilestoneResponse(m, extractCategory(m.getDescription())))
                        .toList();
        return new CareerRoadmapResponse(
                roadmap.getId(),
                roadmap.getWorkspaceId(),
                roadmap.getTitle(),
                humanSummary,
                payload == null ? null : payload.horizon(),
                roadmap.getStatus(),
                roadmap.getVersionNumber(),
                roadmap.getGeneratedAt(),
                ms,
                payload == null ? List.of() : payload.learningObjectives(),
                payload == null ? List.of() : payload.interviewObjectives(),
                payload == null ? List.of() : payload.projectObjectives(),
                payload == null ? List.of() : payload.certificationSuggestions(),
                payload == null ? List.of() : payload.successCriteria(),
                payload == null ? null : payload.estimatedEffortHours(),
                roadmap.getAiProvider(),
                roadmap.getPromptName(),
                roadmap.getPromptVersion());
    }

    public CareerActionPlanResponse toActionPlanResponse(
            UUID workspaceId,
            List<CareerRoadmapResponse> roadmaps,
            List<CareerGoal> goals,
            CareerRoadmapPlan plan) {
        String sequencing = plan == null ? null : plan.sequencingExplanation();
        String motivation = plan == null ? null : plan.motivation();
        String mode = plan == null ? "DETERMINISTIC" : plan.mode();
        if ((sequencing == null || motivation == null) && roadmaps != null && !roadmaps.isEmpty()) {
            RoadmapPayload p = null;
            // sequencing/motivation live in each roadmap payload summary; re-read from first
        }
        return new CareerActionPlanResponse(
                workspaceId,
                roadmaps == null ? List.of() : roadmaps,
                goals == null ? List.of() : goals.stream().map(this::toGoalResponse).toList(),
                sequencing,
                motivation,
                mode,
                plan == null ? null : plan.providerId(),
                plan == null ? null : plan.promptName(),
                plan == null ? null : plan.promptVersion(),
                plan == null ? null : plan.requestId(),
                plan == null ? null : plan.tokensUsed(),
                plan == null ? null : plan.generatedAt());
    }

    public String toAnalysisJson(CareerCoachingResult result) {
        try {
            return objectMapper.writeValueAsString(result);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to serialize coaching analysis", e);
        }
    }

    public CareerCoachingResult readAnalysisJson(String json) {
        if (json == null || json.isBlank()) {
            return null;
        }
        try {
            return objectMapper.readValue(json, CareerCoachingResult.class);
        } catch (Exception e) {
            return null;
        }
    }

    public String toRoadmapJson(CareerRoadmapPlan plan) {
        try {
            return objectMapper.writeValueAsString(plan);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to serialize roadmap plan", e);
        }
    }

    public String toRoadmapPayloadJson(RoadmapPayload payload) {
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to serialize roadmap payload", e);
        }
    }

    public RoadmapPayload readRoadmapPayload(String summaryJson) {
        if (summaryJson == null || summaryJson.isBlank() || !summaryJson.trim().startsWith("{")) {
            return null;
        }
        try {
            return objectMapper.readValue(summaryJson, RoadmapPayload.class);
        } catch (Exception e) {
            return null;
        }
    }

    public String successCriteriaJson(List<String> criteria) {
        return toJsonList(criteria);
    }

    public String embedCategory(String description, String category) {
        String cat = category == null ? "OTHER" : category;
        String body = description == null ? "" : description;
        return "[" + cat + "] " + body;
    }

    public String extractCategory(String description) {
        if (description != null && description.startsWith("[") && description.contains("]")) {
            int end = description.indexOf(']');
            if (end > 1) {
                return description.substring(1, end);
            }
        }
        return "OTHER";
    }

    public String toJsonList(List<String> values) {
        if (values == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(values);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to serialize list", e);
        }
    }

    public List<String> readStringList(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            List<String> list = objectMapper.readValue(json, new TypeReference<>() {});
            return list == null ? List.of() : Collections.unmodifiableList(list);
        } catch (Exception e) {
            return List.of();
        }
    }

    public int countOpenActions(List<CareerActionItem> items) {
        if (items == null) {
            return 0;
        }
        return (int) items.stream()
                .filter(a -> a.getStatus() != null
                        && a.getStatus() != com.aijobhunter.aicareercoach.domain.model.ActionItemStatus.DONE
                        && a.getStatus()
                                != com.aijobhunter.aicareercoach.domain.model.ActionItemStatus.CANCELLED)
                .count();
    }

    public String toProgressJson(CareerProgressSnapshot snapshot) {
        try {
            return objectMapper.writeValueAsString(snapshot);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to serialize progress snapshot", e);
        }
    }

    public CareerProgressSnapshot readProgressJson(String json) {
        if (json == null || json.isBlank()) {
            return null;
        }
        try {
            return objectMapper.readValue(json, CareerProgressSnapshot.class);
        } catch (Exception e) {
            return null;
        }
    }

    public CoachingTipDto toCoachingTipDto(CoachingTip tip) {
        return new CoachingTipDto(tip.code(), tip.message(), tip.severity(), tip.category());
    }

    public CareerCoachResponse toCoachResponse(
            UUID workspaceId, CareerProgressSnapshot snapshot, List<CareerRecommendation> recs) {
        return new CareerCoachResponse(
                workspaceId,
                snapshot.coachingTips().stream().map(this::toCoachingTipDto).toList(),
                snapshot.narrative(),
                snapshot.motivation(),
                snapshot.encouragement(),
                snapshot.explanation(),
                snapshot.mode(),
                snapshot.providerId(),
                snapshot.promptName(),
                snapshot.promptVersion(),
                snapshot.requestId(),
                snapshot.generatedAt(),
                recs == null
                        ? List.of()
                        : recs.stream().map(this::toRecommendationResponse).toList());
    }

    public CareerHealthResponse toHealthResponse(UUID workspaceId, CareerProgressSnapshot snapshot) {
        return new CareerHealthResponse(
                workspaceId,
                snapshot.careerHealth(),
                snapshot.overallProgress(),
                snapshot.completionPercentage(),
                snapshot.goalCompletion(),
                snapshot.milestoneCompletion(),
                snapshot.roadmapCompletion(),
                snapshot.interviewReadiness(),
                healthBand(snapshot.careerHealth()),
                snapshot.generatedAt());
    }

    public CareerMomentumResponse toMomentumResponse(UUID workspaceId, CareerProgressSnapshot snapshot) {
        return new CareerMomentumResponse(
                workspaceId,
                snapshot.momentumScore(),
                snapshot.consistencyScore(),
                snapshot.interviewReadinessDelta(),
                snapshot.practiceScoreTrend(),
                snapshot.mockInterviewTrend(),
                snapshot.applicationSuccessTrend(),
                snapshot.recruiterEngagementTrend(),
                momentumBand(snapshot.momentumScore()),
                snapshot.generatedAt());
    }

    public CareerProgressHistoryResponse toProgressHistory(
            UUID workspaceId, List<CareerProgress> metrics) {
        List<ProgressMetricDto> metricDtos =
                metrics == null ? List.of() : metrics.stream().map(this::toProgressMetric).toList();
        Map<Instant, Map<String, Double>> byTime = new LinkedHashMap<>();
        if (metrics != null) {
            List<CareerProgress> ordered = metrics.stream()
                    .sorted(Comparator.comparing(CareerProgress::getRecordedAt))
                    .toList();
            for (CareerProgress p : ordered) {
                byTime.computeIfAbsent(p.getRecordedAt(), t -> new LinkedHashMap<>())
                        .put(p.getMetricKey(), p.getMetricValue());
            }
        }
        List<ProgressSnapshotPoint> points = new ArrayList<>();
        for (Map.Entry<Instant, Map<String, Double>> e : byTime.entrySet()) {
            Map<String, Double> m = e.getValue();
            if (!m.containsKey(CareerProgressSnapshot.Metrics.OVERALL_PROGRESS)
                    && !m.containsKey(CareerProgressSnapshot.Metrics.CAREER_HEALTH)) {
                continue;
            }
            points.add(new ProgressSnapshotPoint(
                    e.getKey(),
                    m.getOrDefault(CareerProgressSnapshot.Metrics.OVERALL_PROGRESS, 0.0),
                    m.getOrDefault(CareerProgressSnapshot.Metrics.CAREER_HEALTH, 0.0),
                    m.getOrDefault(CareerProgressSnapshot.Metrics.MOMENTUM, 0.0),
                    m.getOrDefault(CareerProgressSnapshot.Metrics.CONSISTENCY, 0.0),
                    m.getOrDefault(CareerProgressSnapshot.Metrics.COMPLETION_PCT, 0.0),
                    m.getOrDefault(CareerProgressSnapshot.Metrics.INTERVIEW_READINESS, 0.0),
                    m.getOrDefault(CareerProgressSnapshot.Metrics.INTERVIEW_READINESS_DELTA, 0.0)));
        }
        return new CareerProgressHistoryResponse(workspaceId, points, metricDtos);
    }

    public String healthBand(double health) {
        if (health >= 75) {
            return "STRONG";
        }
        if (health >= 50) {
            return "MODERATE";
        }
        if (health >= 25) {
            return "AT_RISK";
        }
        return "CRITICAL";
    }

    public String momentumBand(double momentum) {
        if (momentum >= 70) {
            return "ACCELERATING";
        }
        if (momentum >= 45) {
            return "STEADY";
        }
        if (momentum >= 25) {
            return "SLOWING";
        }
        return "STALLED";
    }
}
