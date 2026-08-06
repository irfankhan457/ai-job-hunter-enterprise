package com.aijobhunter.aicareercoach.application.port.acl;

import java.util.UUID;

/** Local ACL snapshot — Interview Intelligence prep workspace. */
public record InterviewPrepSnapshot(
        UUID prepId, UUID profileId, UUID jobId, double readinessScore, String status) {
}
