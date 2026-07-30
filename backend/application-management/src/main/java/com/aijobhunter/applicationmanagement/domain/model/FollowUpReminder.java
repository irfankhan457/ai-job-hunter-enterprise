package com.aijobhunter.applicationmanagement.domain.model;

import java.time.Instant;
import java.util.UUID;

public record FollowUpReminder(
        UUID id, Instant dueAt, String reminderType, String message, boolean completed, Instant completedAt) {
}
