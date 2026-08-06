package com.aijobhunter.companyintelligence.application.port;

import java.util.UUID;

/** Local ACL snapshot — no foreign Application Management types. */
public record ApplicationSnapshot(UUID id, UUID profileId, UUID jobId, String status) {
}
