package com.aijobhunter.applicationmanagement.application.mapper;

import com.aijobhunter.applicationmanagement.application.dto.ApplicationManagementDtos.ActivityDto;
import com.aijobhunter.applicationmanagement.application.dto.ApplicationManagementDtos.ApplicationResponse;
import com.aijobhunter.applicationmanagement.application.dto.ApplicationManagementDtos.ApplicationSummaryResponse;
import com.aijobhunter.applicationmanagement.application.dto.ApplicationManagementDtos.FollowUpDto;
import com.aijobhunter.applicationmanagement.application.dto.ApplicationManagementDtos.InterviewResponse;
import com.aijobhunter.applicationmanagement.application.dto.ApplicationManagementDtos.NoteDto;
import com.aijobhunter.applicationmanagement.application.dto.ApplicationManagementDtos.TimelineDto;
import com.aijobhunter.applicationmanagement.domain.model.ActivityEntry;
import com.aijobhunter.applicationmanagement.domain.model.ApplicationNote;
import com.aijobhunter.applicationmanagement.domain.model.FollowUpReminder;
import com.aijobhunter.applicationmanagement.domain.model.InterviewRecord;
import com.aijobhunter.applicationmanagement.domain.model.JobApplicationAggregate;
import com.aijobhunter.applicationmanagement.domain.model.TimelineEvent;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class ApplicationMapper {

    private final ObjectMapper objectMapper;

    public ApplicationMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public ApplicationResponse toResponse(
            JobApplicationAggregate a, List<TimelineEvent> timeline, List<ActivityEntry> activity) {
        return new ApplicationResponse(
                a.getId(),
                a.getTenantId(),
                a.getOwnerUserId(),
                a.getProfileId(),
                a.getJobId(),
                a.getResumeOptimizationId(),
                a.getCoverLetterRef(),
                a.getStatus(),
                a.getStatusVersion(),
                a.getRowVersion(),
                a.getTitleSnapshot(),
                a.getCompanySnapshot(),
                a.getRecruiterName(),
                a.getRecruiterEmail(),
                a.getRecruiterPhone(),
                a.getRecruiterCompany(),
                a.getAppliedAt(),
                a.getInterviewCount(),
                a.getNextInterviewAt(),
                a.getNextFollowUpAt(),
                a.getOfferAmount(),
                a.getOfferCurrency(),
                a.getOfferDeadline(),
                a.getOfferNotes(),
                a.getRejectionReason(),
                a.getRejectedAt(),
                a.getWithdrawalReason(),
                a.getWithdrawnAt(),
                readNotes(a.getNotesJson()).stream()
                        .map(n -> new NoteDto(n.id(), n.authorUserId(), n.body(), n.createdAt()))
                        .toList(),
                readInterviews(a.getInterviewsJson()).stream()
                        .map(i -> new InterviewResponse(
                                i.id(),
                                i.interviewType(),
                                i.scheduledAt(),
                                i.location(),
                                i.interviewers(),
                                i.outcome(),
                                i.notes(),
                                i.status()))
                        .toList(),
                readFollowUps(a.getFollowUpsJson()).stream()
                        .map(f -> new FollowUpDto(
                                f.id(), f.dueAt(), f.reminderType(), f.message(), f.completed(), f.completedAt()))
                        .toList(),
                timeline == null
                        ? List.of()
                        : timeline.stream()
                                .map(t -> new TimelineDto(
                                        t.getId(),
                                        t.getEventType(),
                                        t.getFromStatus(),
                                        t.getToStatus(),
                                        t.getDetail(),
                                        t.getActorUserId(),
                                        t.getCreatedAt()))
                                .toList(),
                activity == null
                        ? List.of()
                        : activity.stream()
                                .map(x -> new ActivityDto(
                                        x.getId(),
                                        x.getActivityType(),
                                        x.getSummary(),
                                        x.getPayloadJson(),
                                        x.getActorUserId(),
                                        x.getCreatedAt()))
                                .toList(),
                readMap(a.getMetricsJson()),
                a.getCreatedAt(),
                a.getUpdatedAt());
    }

    public ApplicationSummaryResponse toSummary(JobApplicationAggregate a) {
        return new ApplicationSummaryResponse(
                a.getId(),
                a.getProfileId(),
                a.getJobId(),
                a.getStatus(),
                a.getTitleSnapshot(),
                a.getCompanySnapshot(),
                a.getNextFollowUpAt(),
                a.getNextInterviewAt(),
                a.getUpdatedAt());
    }

    public String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception e) {
            return value instanceof List ? "[]" : "{}";
        }
    }

    public List<ApplicationNote> readNotes(String json) {
        return readList(json, new TypeReference<>() {});
    }

    public List<InterviewRecord> readInterviews(String json) {
        return readList(json, new TypeReference<>() {});
    }

    public List<FollowUpReminder> readFollowUps(String json) {
        return readList(json, new TypeReference<>() {});
    }

    public Map<String, Object> readMap(String json) {
        if (json == null || json.isBlank()) {
            return Map.of();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<LinkedHashMap<String, Object>>() {});
        } catch (Exception e) {
            return Map.of();
        }
    }

    private <T> List<T> readList(String json, TypeReference<List<T>> type) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            List<T> list = objectMapper.readValue(json, type);
            return list == null ? List.of() : list;
        } catch (Exception e) {
            return List.of();
        }
    }
}
