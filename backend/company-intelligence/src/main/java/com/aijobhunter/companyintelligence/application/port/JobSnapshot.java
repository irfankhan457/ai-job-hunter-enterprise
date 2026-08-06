package com.aijobhunter.companyintelligence.application.port;

import java.util.UUID;

/** Local ACL snapshot — no foreign Job Intelligence types. */
public record JobSnapshot(UUID id, String title, String company) {
}
