package com.aijobhunter.coverletterintelligence.application.port.acl;

import java.util.UUID;

/** Local ACL snapshot — Application Management. */
public record ApplicationSnapshot(UUID id, UUID profileId, UUID jobId, String status) {
}
