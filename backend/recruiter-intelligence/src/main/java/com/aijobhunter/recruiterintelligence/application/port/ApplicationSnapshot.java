package com.aijobhunter.recruiterintelligence.application.port;

import java.util.UUID;

public record ApplicationSnapshot(UUID id, UUID profileId, UUID jobId, String status) {
}
