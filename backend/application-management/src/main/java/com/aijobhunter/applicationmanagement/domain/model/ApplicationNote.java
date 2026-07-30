package com.aijobhunter.applicationmanagement.domain.model;

import java.time.Instant;
import java.util.UUID;

public record ApplicationNote(UUID id, UUID authorUserId, String body, Instant createdAt) {
}
